package py.gov.mitic.antsv.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.cms.Attribute;
import org.bouncycastle.asn1.cms.AttributeTable;
import org.bouncycastle.asn1.cms.CMSAttributes;
import org.bouncycastle.asn1.cms.Time;
import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x500.style.IETFUtils;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cms.CMSException;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignerDigestMismatchException;
import org.bouncycastle.cms.CMSVerifierCertificateNotValidException;
import org.bouncycastle.cms.SignerInformation;
import org.bouncycastle.cms.jcajce.JcaSimpleSignerInfoVerifierBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.springframework.stereotype.Service;
import py.gov.mitic.antsv.config.FirmaDigitalProperties;
import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.security.AlmacenConfianzaFirma;
import py.gov.mitic.antsv.service.FirmaPdfValidacionService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.InvalidAlgorithmParameterException;
import java.security.Provider;
import java.security.cert.CertPathBuilder;
import java.security.cert.CertPathBuilderException;
import java.security.cert.CertStore;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.CollectionCertStoreParameters;
import java.security.cert.PKIXBuilderParameters;
import java.security.cert.X509CertSelector;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Verifica la firma embebida en el PDF del resultado, hasta el nivel configurado en
 * {@code antsv.firma-digital.nivel}:
 *
 * <ol>
 *   <li><b>Presencia</b>: el PDF tiene al menos una firma (los sellos de tiempo de
 *       documento, {@code ETSI.RFC3161}, no cuentan como firma).</li>
 *   <li><b>Integridad</b>: cada firma es CMS valida sobre los bytes que declara cubrir,
 *       y entre todas cubren el archivo hasta el final. Si despues de la ultima firma
 *       hay algo mas que espacios en blanco, el documento se modifico despues de firmarse.</li>
 *   <li><b>Confianza</b>: el certificado de cada firmante esta vigente hoy, sirve para
 *       firmar y encadena a una AC raiz del almacen de confianza.</li>
 * </ol>
 *
 * <p>No consulta revocacion (OCSP/CRL) ni verifica sellos de tiempo: eso seria el
 * nivel siguiente. Por eso la vigencia se evalua a la fecha de recepcion y no a la
 * fecha de firma, que la declara el propio firmante y se puede falsear.</p>
 */
@Slf4j
@Service
public class FirmaPdfValidacionServiceImpl implements FirmaPdfValidacionService {

    private static final String DOCUMENTO = "El PDF del resultado";

    private static final Set<String> FORMATOS_SOPORTADOS = Set.of(
            "adbe.pkcs7.detached",      // PAdES basico / PKCS#7 desacoplado
            "ETSI.CAdES.detached");     // PAdES-BES y superiores

    private static final String SELLO_TIEMPO_DOCUMENTO = "ETSI.RFC3161";

    /** MD5 y SHA-1: ya no garantizan que el resumen firmado sea el del documento. */
    private static final Set<String> RESUMENES_DEBILES = Set.of(
            "1.2.840.113549.2.5",       // MD5
            "1.3.14.3.2.26");           // SHA-1

    /** Posiciones de {@code keyUsage}: digitalSignature y nonRepudiation (contentCommitment). */
    private static final int USO_FIRMA_DIGITAL = 0;
    private static final int USO_NO_REPUDIO = 1;

    /** Una instancia propia, sin registrar el proveedor en toda la JVM. */
    private static final Provider BOUNCY_CASTLE = new BouncyCastleProvider();

    private final NivelVerificacionFirmaEnum nivel;
    private final AlmacenConfianzaFirma almacenConfianza;

    public FirmaPdfValidacionServiceImpl(FirmaDigitalProperties propiedades,
                                         AlmacenConfianzaFirma almacenConfianza) {
        this.nivel = propiedades.nivel();
        this.almacenConfianza = almacenConfianza;
    }

    @Override
    public FirmaPdfInfo verificar(byte[] pdf) {
        List<FirmaEmbebida> firmas = leerFirmas(pdf);

        if (firmas.isEmpty()) {
            return FirmaPdfInfo.sinFirma();
        }
        if (!nivel.incluye(NivelVerificacionFirmaEnum.INTEGRIDAD)) {
            return new FirmaPdfInfo(true, nivel, firmas.size(), null, null, null, null, null);
        }

        firmas.forEach(firma -> validarRango(pdf, firma));
        validarCobertura(pdf, firmas);

        Date ahora = new Date();
        FirmaPdfInfo ultima = null;
        for (FirmaEmbebida firma : firmas) {
            ultima = verificarFirma(pdf, firma, ahora);
        }
        log.debug("Firma del PDF verificada ({}): {} firma(s), ultima de {} emitida por {}",
                nivel, firmas.size(), ultima.firmante(), ultima.emisor());
        return ultima;
    }

    // ------------------------------------------------------------------
    // Nivel 1: presencia
    // ------------------------------------------------------------------

    private List<FirmaEmbebida> leerFirmas(byte[] pdf) {
        List<FirmaEmbebida> firmas = new ArrayList<>();
        try (PDDocument documento = Loader.loadPDF(pdf)) {
            for (PDSignature firma : documento.getSignatureDictionaries()) {
                if (SELLO_TIEMPO_DOCUMENTO.equals(firma.getSubFilter())) {
                    continue;
                }
                int[] rango = firma.getByteRange();
                firmas.add(new FirmaEmbebida(
                        firmas.size() + 1,
                        firma.getName(),
                        firma.getSubFilter(),
                        rango == null ? null : rango.clone(),
                        firma.getSignDate()));
            }
        } catch (IOException ex) {
            throw new NegocioException(DOCUMENTO + " no se pudo leer: la estructura del archivo esta danada", ex);
        }

        // Numeradas en orden de aparicion en el archivo; la ultima es la que tiene que
        // llegar hasta el final.
        firmas.sort(Comparator.comparingLong(FirmaEmbebida::fin));
        List<FirmaEmbebida> ordenadas = new ArrayList<>(firmas.size());
        for (int i = 0; i < firmas.size(); i++) {
            ordenadas.add(firmas.get(i).conNumero(i + 1, firmas.size()));
        }
        return ordenadas;
    }

    // ------------------------------------------------------------------
    // Nivel 2: integridad
    // ------------------------------------------------------------------

    /**
     * El {@code ByteRange} tiene que ser {@code [0, a, b, c]} y el hueco entre {@code a}
     * y {@code b} tiene que ser exactamente la cadena hexadecimal {@code <...>} de
     * {@code /Contents}. Si no, la firma podria estar cubriendo otra cosa.
     */
    private void validarRango(byte[] pdf, FirmaEmbebida firma) {
        int[] r = firma.rango();
        boolean valido = r != null && r.length == 4
                && r[0] == 0 && r[1] > 0 && r[2] > r[1] + 1 && r[3] >= 0
                && (long) r[2] + r[3] <= pdf.length
                && pdf[r[1]] == '<' && pdf[r[2] - 1] == '>';
        if (!valido) {
            throw new NegocioException(DOCUMENTO + " tiene una firma" + firma.referencia()
                    + " con un rango de bytes invalido");
        }
    }

    /**
     * Lo que queda despues de la ultima firma no esta firmado por nadie. Se toleran
     * solo espacios en blanco (algunos generadores agregan un salto de linea final).
     *
     * <p>Esto rechaza tambien los PDF con informacion de validacion a largo plazo
     * (LTV/DSS) agregada despues de firmar, que va como actualizacion incremental.</p>
     */
    private void validarCobertura(byte[] pdf, List<FirmaEmbebida> firmas) {
        long fin = firmas.get(firmas.size() - 1).fin();
        for (long i = fin; i < pdf.length; i++) {
            if (!esEspacio(pdf[(int) i])) {
                throw new NegocioException(DOCUMENTO + " fue modificado despues de firmarse: "
                        + "tiene " + (pdf.length - fin) + " bytes agregados que ninguna firma cubre");
            }
        }
    }

    private FirmaPdfInfo verificarFirma(byte[] pdf, FirmaEmbebida firma, Date ahora) {
        if (!FORMATOS_SOPORTADOS.contains(firma.formato())) {
            throw new NegocioException(DOCUMENTO + " tiene una firma" + firma.referencia()
                    + " en un formato no soportado (" + firma.formato()
                    + "); se aceptan PAdES / PKCS#7 desacoplado");
        }

        CMSSignedData cms;
        try {
            cms = new CMSSignedData(new CMSProcessableByteArray(contenidoFirmado(pdf, firma.rango())),
                    contenidoCms(pdf, firma.rango()));
        } catch (CMSException | IllegalArgumentException ex) {
            throw new NegocioException(DOCUMENTO + " tiene una firma" + firma.referencia()
                    + " con estructura invalida", ex);
        }

        Collection<SignerInformation> firmantes = cms.getSignerInfos().getSigners();
        if (firmantes.size() != 1) {
            throw new NegocioException(DOCUMENTO + " tiene una firma" + firma.referencia()
                    + " con " + firmantes.size() + " firmantes; se espera exactamente uno");
        }
        SignerInformation firmante = firmantes.iterator().next();

        if (RESUMENES_DEBILES.contains(firmante.getDigestAlgOID())) {
            throw new NegocioException(DOCUMENTO + " tiene una firma" + firma.referencia()
                    + " con un algoritmo de resumen inseguro (MD5 o SHA-1)");
        }

        X509CertificateHolder titular = certificadoDelFirmante(cms, firmante, firma);
        X509Certificate certificado = aX509(titular, firma);

        verificarCriptografia(firmante, certificado, firma);

        if (nivel.incluye(NivelVerificacionFirmaEnum.CONFIANZA)) {
            validarConfianza(certificado, cms, firma, ahora);
        }

        return new FirmaPdfInfo(
                true,
                nivel,
                firma.total(),
                atributo(certificado, BCStyle.CN, true),
                atributo(certificado, BCStyle.SERIALNUMBER, true),
                atributo(certificado, BCStyle.CN, false),
                certificado.getSerialNumber().toString(16).toUpperCase(),
                fechaDeclarada(firmante, firma));
    }

    private void verificarCriptografia(SignerInformation firmante, X509Certificate certificado,
                                       FirmaEmbebida firma) {
        boolean valida;
        try {
            valida = firmante.verify(new JcaSimpleSignerInfoVerifierBuilder()
                    .setProvider(BOUNCY_CASTLE)
                    .build(certificado));
        } catch (CMSSignerDigestMismatchException ex) {
            // El resumen firmado no coincide con los bytes: se toco el contenido.
            throw new NegocioException(DOCUMENTO + " fue modificado despues de firmarse"
                    + firma.referencia(), ex);
        } catch (CMSVerifierCertificateNotValidException ex) {
            // BouncyCastle lo lanza si la fecha de firma declarada cae fuera de la vigencia.
            throw new NegocioException(DOCUMENTO + ": el certificado del firmante" + firma.referencia()
                    + " no estaba vigente en la fecha de firma (" + vigencia(certificado) + ")", ex);
        } catch (CMSException | OperatorCreationException ex) {
            throw new NegocioException(DOCUMENTO + ": no se pudo verificar la firma" + firma.referencia(), ex);
        }
        if (!valida) {
            throw new NegocioException(DOCUMENTO + ": la firma" + firma.referencia()
                    + " no corresponde al certificado que declara");
        }
    }

    // ------------------------------------------------------------------
    // Nivel 3: confianza
    // ------------------------------------------------------------------

    private void validarConfianza(X509Certificate certificado, CMSSignedData cms,
                                  FirmaEmbebida firma, Date ahora) {
        try {
            certificado.checkValidity(ahora);
        } catch (CertificateExpiredException | CertificateNotYetValidException ex) {
            throw new NegocioException(DOCUMENTO + ": el certificado del firmante" + firma.referencia()
                    + " no esta vigente (" + vigencia(certificado) + ")", ex);
        }

        boolean[] usos = certificado.getKeyUsage();
        if (usos != null && !usos[USO_FIRMA_DIGITAL] && !usos[USO_NO_REPUDIO]) {
            throw new NegocioException(DOCUMENTO + ": el certificado del firmante" + firma.referencia()
                    + " no esta habilitado para firmar");
        }

        // Candidatas para armar la cadena: las del almacen y las que trae la propia firma.
        // Las de la firma no aportan confianza por si solas: el camino igual tiene que
        // terminar en una raiz del almacen.
        List<X509Certificate> candidatas = new ArrayList<>(almacenConfianza.intermedias());
        for (X509CertificateHolder embebido : cms.getCertificates().getMatches(null)) {
            candidatas.add(aX509(embebido, firma));
        }

        try {
            X509CertSelector objetivo = new X509CertSelector();
            objetivo.setCertificate(certificado);

            PKIXBuilderParameters parametros = new PKIXBuilderParameters(almacenConfianza.anclas(), objetivo);
            parametros.setDate(ahora);
            parametros.setRevocationEnabled(false);   // nivel 4, pendiente
            parametros.addCertStore(CertStore.getInstance("Collection",
                    new CollectionCertStoreParameters(candidatas)));

            CertPathBuilder.getInstance("PKIX").build(parametros);
        } catch (CertPathBuilderException ex) {
            log.debug("Sin cadena de confianza para {}: {}",
                    certificado.getSubjectX500Principal(), ex.getMessage());
            throw new NegocioException(DOCUMENTO + ": el certificado del firmante" + firma.referencia()
                    + " (emitido por " + atributo(certificado, BCStyle.CN, false)
                    + ") no pertenece a una AC reconocida", ex);
        } catch (InvalidAlgorithmParameterException ex) {
            // Almacen sin raices: FirmaDigitalConfig impide arrancar asi con nivel CONFIANZA.
            throw new IllegalStateException("El almacen de confianza de firmas no tiene AC raiz", ex);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo validar la cadena de certificados", ex);
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    /** Los bytes que la firma dice cubrir: todo el archivo salvo el hueco de /Contents. */
    private static byte[] contenidoFirmado(byte[] pdf, int[] rango) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream(rango[1] + rango[3]);
        salida.write(pdf, rango[0], rango[1]);
        salida.write(pdf, rango[2], rango[3]);
        return salida.toByteArray();
    }

    /**
     * El CMS esta en el hueco del ByteRange, como hexadecimal entre {@code <} y {@code >},
     * rellenado con ceros al final. Se lee del archivo y no del diccionario para estar
     * seguros de verificar exactamente lo que no cubre la firma.
     */
    private static byte[] contenidoCms(byte[] pdf, int[] rango) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream((rango[2] - rango[1]) / 2);
        int alto = -1;
        for (int i = rango[1] + 1; i < rango[2] - 1; i++) {
            int digito = Character.digit(pdf[i], 16);
            if (digito < 0) {
                if (esEspacio(pdf[i])) {
                    continue;
                }
                throw new IllegalArgumentException("Caracter no hexadecimal en /Contents");
            }
            if (alto < 0) {
                alto = digito;
            } else {
                salida.write((alto << 4) | digito);
                alto = -1;
            }
        }
        if (alto >= 0) {
            salida.write(alto << 4);
        }
        return salida.toByteArray();
    }

    private static X509CertificateHolder certificadoDelFirmante(CMSSignedData cms, SignerInformation firmante,
                                                               FirmaEmbebida firma) {
        @SuppressWarnings("unchecked")
        Collection<X509CertificateHolder> coincidencias = cms.getCertificates().getMatches(firmante.getSID());
        if (coincidencias.isEmpty()) {
            throw new NegocioException(DOCUMENTO + ": la firma" + firma.referencia()
                    + " no incluye el certificado del firmante");
        }
        return coincidencias.iterator().next();
    }

    private static X509Certificate aX509(X509CertificateHolder titular, FirmaEmbebida firma) {
        try {
            // Sin proveedor: el X509Certificate de la JDK es el que mejor entiende el PKIX de la JDK.
            return new JcaX509CertificateConverter().getCertificate(titular);
        } catch (CertificateException ex) {
            throw new NegocioException(DOCUMENTO + ": la firma" + firma.referencia()
                    + " tiene un certificado ilegible", ex);
        }
    }

    /** Un atributo del titular ({@code delTitular}) o del emisor del certificado. */
    private static String atributo(X509Certificate certificado, ASN1ObjectIdentifier tipo, boolean delTitular) {
        X500Name nombre = X500Name.getInstance((delTitular
                ? certificado.getSubjectX500Principal()
                : certificado.getIssuerX500Principal()).getEncoded());
        RDN[] valores = nombre.getRDNs(tipo);
        return valores.length == 0 ? null : IETFUtils.valueToString(valores[0].getFirst().getValue());
    }

    /** Primero el atributo firmado signingTime; si no esta, el /M del diccionario. */
    private static LocalDateTime fechaDeclarada(SignerInformation firmante, FirmaEmbebida firma) {
        Date fecha = null;
        AttributeTable atributos = firmante.getSignedAttributes();
        Attribute signingTime = atributos == null ? null : atributos.get(CMSAttributes.signingTime);
        if (signingTime != null && signingTime.getAttrValues().size() > 0) {
            fecha = Time.getInstance(signingTime.getAttrValues().getObjectAt(0)).getDate();
        } else if (firma.fechaDiccionario() != null) {
            fecha = firma.fechaDiccionario().getTime();
        }
        return fecha == null ? null : LocalDateTime.ofInstant(fecha.toInstant(), ZoneId.systemDefault());
    }

    private static String vigencia(X509Certificate certificado) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        return "valido del " + formato.format(certificado.getNotBefore())
                + " al " + formato.format(certificado.getNotAfter());
    }

    private static boolean esEspacio(byte b) {
        return b == ' ' || b == '\n' || b == '\r' || b == '\t' || b == '\f' || b == 0;
    }

    /** Lo que se lee del diccionario de firma, antes de verificar nada. */
    private record FirmaEmbebida(int numero, String nombre, String formato, int[] rango,
                                 Calendar fechaDiccionario, int total) {

        FirmaEmbebida(int numero, String nombre, String formato, int[] rango, Calendar fechaDiccionario) {
            this(numero, nombre, formato, rango, fechaDiccionario, 1);
        }

        FirmaEmbebida conNumero(int nuevoNumero, int nuevoTotal) {
            return new FirmaEmbebida(nuevoNumero, nombre, formato, rango, fechaDiccionario, nuevoTotal);
        }

        /** Hasta donde llega la firma; un rango ilegible ordena primero y lo rechaza validarRango. */
        long fin() {
            return rango == null || rango.length != 4 ? -1 : (long) rango[2] + rango[3];
        }

        /** Para los mensajes: solo se aclara cual firma si hay mas de una. */
        String referencia() {
            return total > 1 ? " (" + numero + " de " + total + ")" : "";
        }
    }
}
