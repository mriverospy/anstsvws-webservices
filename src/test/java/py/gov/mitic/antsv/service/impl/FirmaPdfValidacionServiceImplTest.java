package py.gov.mitic.antsv.service.impl;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.bouncycastle.asn1.ASN1EncodableVector;
import org.bouncycastle.asn1.DERSet;
import org.bouncycastle.asn1.cms.Attribute;
import org.bouncycastle.asn1.cms.AttributeTable;
import org.bouncycastle.asn1.cms.CMSAttributes;
import org.bouncycastle.asn1.cms.Time;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.DefaultSignedAttributeTableGenerator;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import py.gov.mitic.antsv.config.FirmaDigitalProperties;
import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.security.AlmacenConfianzaFirma;
import py.gov.mitic.antsv.service.FirmaPdfValidacionService.FirmaPdfInfo;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas con firmas reales: cada caso genera su PDF firmado con una PKI de prueba
 * (raiz, intermedia, firmante), asi no hay archivos binarios que mantener ni
 * certificados de prueba que venzan.
 */
class FirmaPdfValidacionServiceImplTest {

    private static final AtomicLong SERIE = new AtomicLong(1000);

    private static KeyPair clavesRaiz;
    private static KeyPair clavesIntermedia;
    private static KeyPair clavesFirmante;
    private static X509Certificate raiz;
    private static X509Certificate intermedia;
    private static X509Certificate firmante;
    private static byte[] pdfSinFirma;

    @BeforeAll
    static void prepararPki() throws Exception {
        clavesRaiz = claves();
        clavesIntermedia = claves();
        clavesFirmante = claves();

        raiz = certificado("CN=AC Raiz Prueba", clavesRaiz, "CN=AC Raiz Prueba", clavesRaiz.getPrivate(),
                true, KeyUsage.keyCertSign | KeyUsage.cRLSign, vigente());
        intermedia = certificado("CN=AC Prestadora Prueba", clavesIntermedia, "CN=AC Raiz Prueba",
                clavesRaiz.getPrivate(), true, KeyUsage.keyCertSign | KeyUsage.cRLSign, vigente());
        firmante = certificado("CN=Juan Perez,SERIALNUMBER=CI1234567", clavesFirmante, "CN=AC Prestadora Prueba",
                clavesIntermedia.getPrivate(), false, KeyUsage.digitalSignature | KeyUsage.nonRepudiation, vigente());

        try (PDDocument documento = new PDDocument()) {
            documento.addPage(new PDPage());
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            documento.save(salida);
            pdfSinFirma = salida.toByteArray();
        }
    }

    // ------------------------------------------------------------------
    // Nivel 1: presencia
    // ------------------------------------------------------------------

    @Test
    void sinFirmaDevuelveNoFirmado() {
        FirmaPdfInfo info = validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(pdfSinFirma);

        assertFalse(info.firmado());
        assertEquals(0, info.cantidadFirmas());
    }

    @Test
    void nivelPresenciaNoVerificaLaFirma() throws Exception {
        byte[] alterado = alterarDentroDelRango(firmar(pdfSinFirma, firmante, clavesFirmante, intermedia));

        FirmaPdfInfo info = validador(NivelVerificacionFirmaEnum.PRESENCIA).verificar(alterado);

        assertTrue(info.firmado());
        assertNull(info.firmante());
    }

    @Test
    void pdfIlegibleSeRechazaConMensajeClaro() {
        byte[] basura = "%PDF-1.7\nesto no es un pdf".getBytes(StandardCharsets.ISO_8859_1);

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(basura));
        assertTrue(ex.getMessage().contains("no se pudo leer"), ex.getMessage());
    }

    // ------------------------------------------------------------------
    // Nivel 2: integridad
    // ------------------------------------------------------------------

    @Test
    void firmaValidaDevuelveLosDatosDelFirmante() throws Exception {
        byte[] pdf = firmar(pdfSinFirma, firmante, clavesFirmante, intermedia);

        FirmaPdfInfo info = validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(pdf);

        assertTrue(info.firmado());
        assertEquals(NivelVerificacionFirmaEnum.CONFIANZA, info.nivelVerificado());
        assertEquals(1, info.cantidadFirmas());
        assertEquals("Juan Perez", info.firmante());
        assertEquals("CI1234567", info.documentoFirmante());
        assertEquals("AC Prestadora Prueba", info.emisor());
        assertTrue(info.fechaFirmaDeclarada() != null);
    }

    @Test
    void contenidoAgregadoDespuesDeFirmarSeRechaza() throws Exception {
        byte[] pdf = concatenar(firmar(pdfSinFirma, firmante, clavesFirmante, intermedia),
                "\n1 0 obj\n(agregado)\nendobj\n%%EOF\n".getBytes(StandardCharsets.ISO_8859_1));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.INTEGRIDAD).verificar(pdf));
        assertTrue(ex.getMessage().contains("modificado despues de firmarse"), ex.getMessage());
    }

    @Test
    void espaciosAlFinalSeToleran() throws Exception {
        byte[] pdf = concatenar(firmar(pdfSinFirma, firmante, clavesFirmante, intermedia),
                "\r\n  \n".getBytes(StandardCharsets.ISO_8859_1));

        assertTrue(validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(pdf).firmado());
    }

    @Test
    void contenidoAlteradoDentroDeLoFirmadoSeRechaza() throws Exception {
        byte[] alterado = alterarDentroDelRango(firmar(pdfSinFirma, firmante, clavesFirmante, intermedia));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.INTEGRIDAD).verificar(alterado));
        assertTrue(ex.getMessage().contains("modificado despues de firmarse"), ex.getMessage());
    }

    @Test
    void resumenSha1SeRechaza() throws Exception {
        byte[] pdf = firmar(pdfSinFirma, firmante, clavesFirmante, "SHA1withRSA", intermedia);

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.INTEGRIDAD).verificar(pdf));
        assertTrue(ex.getMessage().contains("inseguro"), ex.getMessage());
    }

    @Test
    void nivelIntegridadAceptaCertificadoDeCualquierAc() throws Exception {
        KeyPair ajenas = claves();
        X509Certificate autofirmado = certificado("CN=Cualquiera", ajenas, "CN=Cualquiera", ajenas.getPrivate(),
                false, KeyUsage.digitalSignature, vigente());

        FirmaPdfInfo info = validador(NivelVerificacionFirmaEnum.INTEGRIDAD)
                .verificar(firmar(pdfSinFirma, autofirmado, ajenas));

        assertTrue(info.firmado());
        assertEquals("Cualquiera", info.firmante());
    }

    // ------------------------------------------------------------------
    // Nivel 3: confianza
    // ------------------------------------------------------------------

    @Test
    void intermediaQueSoloEstaEnElAlmacenArmaLaCadena() throws Exception {
        // La firma trae solo el certificado del firmante, como hacen muchos firmadores.
        byte[] pdf = firmar(pdfSinFirma, firmante, clavesFirmante);

        AlmacenConfianzaFirma almacen = AlmacenConfianzaFirma.de(List.of(raiz, intermedia));

        assertTrue(validador(NivelVerificacionFirmaEnum.CONFIANZA, almacen).verificar(pdf).firmado());
    }

    @Test
    void sinLaIntermediaNoHayCadena() throws Exception {
        byte[] pdf = firmar(pdfSinFirma, firmante, clavesFirmante);

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(pdf));
        assertTrue(ex.getMessage().contains("no pertenece a una AC reconocida"), ex.getMessage());
    }

    @Test
    void certificadoDeOtraAcSeRechaza() throws Exception {
        KeyPair clavesOtraRaiz = claves();
        KeyPair ajenas = claves();
        X509Certificate otro = certificado("CN=Impostor", ajenas, "CN=AC Raiz Prueba", clavesOtraRaiz.getPrivate(),
                false, KeyUsage.digitalSignature, vigente());

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(firmar(pdfSinFirma, otro, ajenas)));
        assertTrue(ex.getMessage().contains("no pertenece a una AC reconocida"), ex.getMessage());
    }

    @Test
    void certificadoVencidoSeRechaza() throws Exception {
        KeyPair propias = claves();
        Date[] vencido = {Date.from(Instant.now().minus(Duration.ofDays(400))),
                Date.from(Instant.now().minus(Duration.ofDays(35)))};
        X509Certificate viejo = certificado("CN=Vencido,SERIALNUMBER=CI7654321", propias, "CN=AC Prestadora Prueba",
                clavesIntermedia.getPrivate(), false, KeyUsage.digitalSignature, vencido);
        // Firmado cuando todavia estaba vigente, y recibido ahora.
        Calendar cuandoFirmo = Calendar.getInstance();
        cuandoFirmo.setTime(Date.from(Instant.now().minus(Duration.ofDays(40))));

        byte[] pdf = firmar(pdfSinFirma, viejo, propias, "SHA256withRSA", cuandoFirmo, intermedia);

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(pdf));
        assertTrue(ex.getMessage().contains("no esta vigente"), ex.getMessage());
    }

    @Test
    void certificadoSinUsoDeFirmaSeRechaza() throws Exception {
        KeyPair propias = claves();
        X509Certificate cifrado = certificado("CN=Solo cifrado", propias, "CN=AC Prestadora Prueba",
                clavesIntermedia.getPrivate(), false, KeyUsage.keyEncipherment, vigente());

        NegocioException ex = assertThrows(NegocioException.class,
                () -> validador(NivelVerificacionFirmaEnum.CONFIANZA)
                        .verificar(firmar(pdfSinFirma, cifrado, propias, intermedia)));
        assertTrue(ex.getMessage().contains("no esta habilitado para firmar"), ex.getMessage());
    }

    @Test
    void dosFirmasValidasSeAceptanYSeInformaLaUltima() throws Exception {
        KeyPair propias = claves();
        X509Certificate segundo = certificado("CN=Director Medico", propias, "CN=AC Prestadora Prueba",
                clavesIntermedia.getPrivate(), false, KeyUsage.nonRepudiation, vigente());

        byte[] unaFirma = firmar(pdfSinFirma, firmante, clavesFirmante, intermedia);
        byte[] dosFirmas = firmar(unaFirma, segundo, propias, intermedia);

        FirmaPdfInfo info = validador(NivelVerificacionFirmaEnum.CONFIANZA).verificar(dosFirmas);

        assertEquals(2, info.cantidadFirmas());
        assertEquals("Director Medico", info.firmante());
    }

    // ------------------------------------------------------------------
    // Almacen de confianza
    // ------------------------------------------------------------------

    @Test
    void almacenSeparaRaicesDeIntermedias() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(null, null);
        keyStore.setCertificateEntry("raiz", raiz);
        keyStore.setCertificateEntry("intermedia", intermedia);

        AlmacenConfianzaFirma almacen = AlmacenConfianzaFirma.desde(keyStore);

        assertEquals(1, almacen.anclas().size());
        assertEquals(raiz, almacen.anclas().iterator().next().getTrustedCert());
        assertEquals(List.of(intermedia), almacen.intermedias());
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private static FirmaPdfValidacionServiceImpl validador(NivelVerificacionFirmaEnum nivel) {
        return validador(nivel, AlmacenConfianzaFirma.de(List.of(raiz)));
    }

    private static FirmaPdfValidacionServiceImpl validador(NivelVerificacionFirmaEnum nivel,
                                                           AlmacenConfianzaFirma almacen) {
        return new FirmaPdfValidacionServiceImpl(
                new FirmaDigitalProperties(nivel, null, "PKCS12", null), almacen);
    }

    private static byte[] firmar(byte[] pdf, X509Certificate certificado, KeyPair claves,
                                 X509Certificate... cadena) throws Exception {
        return firmar(pdf, certificado, claves, "SHA256withRSA", cadena);
    }

    private static byte[] firmar(byte[] pdf, X509Certificate certificado, KeyPair claves, String algoritmo,
                                 X509Certificate... cadena) throws Exception {
        return firmar(pdf, certificado, claves, algoritmo, Calendar.getInstance(), cadena);
    }

    /** Firma PAdES basica (adbe.pkcs7.detached) como actualizacion incremental. */
    private static byte[] firmar(byte[] pdf, X509Certificate certificado, KeyPair claves, String algoritmo,
                                 Calendar fecha, X509Certificate... cadena) throws Exception {
        try (PDDocument documento = Loader.loadPDF(pdf)) {
            PDSignature firma = new PDSignature();
            firma.setFilter(PDSignature.FILTER_ADOBE_PPKLITE);
            firma.setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED);
            firma.setName(certificado.getSubjectX500Principal().getName());
            firma.setSignDate(fecha);

            documento.addSignature(firma, contenido -> {
                try {
                    CMSSignedDataGenerator generador = new CMSSignedDataGenerator();
                    // signingTime firmado con la misma fecha que el /M del diccionario.
                    ASN1EncodableVector atributos = new ASN1EncodableVector();
                    atributos.add(new Attribute(CMSAttributes.signingTime, new DERSet(new Time(fecha.getTime()))));
                    generador.addSignerInfoGenerator(new JcaSignerInfoGeneratorBuilder(
                            new JcaDigestCalculatorProviderBuilder().build())
                            .setSignedAttributeGenerator(
                                    new DefaultSignedAttributeTableGenerator(new AttributeTable(atributos)))
                            .build(new JcaContentSignerBuilder(algoritmo).build(claves.getPrivate()), certificado));
                    X509Certificate[] certificados = Arrays.copyOf(new X509Certificate[]{certificado}, cadena.length + 1);
                    System.arraycopy(cadena, 0, certificados, 1, cadena.length);
                    generador.addCertificates(new JcaCertStore(List.of(certificados)));
                    return generador.generate(new CMSProcessableByteArray(contenido.readAllBytes()), false)
                            .getEncoded();
                } catch (Exception ex) {
                    throw new java.io.IOException(ex);
                }
            });

            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            documento.saveIncremental(salida);
            return salida.toByteArray();
        }
    }

    /**
     * Cambia un byte del comentario binario de la cabecera ({@code %âãÏÓ}): el PDF sigue
     * siendo legible, pero ya no es lo que se firmo.
     */
    private static byte[] alterarDentroDelRango(byte[] pdf) {
        byte[] copia = pdf.clone();
        int comentario = new String(copia, StandardCharsets.ISO_8859_1).indexOf('%', 1);
        copia[comentario + 1] ^= 0x01;
        return copia;
    }

    private static byte[] concatenar(byte[] a, byte[] b) {
        byte[] resultado = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, resultado, a.length, b.length);
        return resultado;
    }

    private static KeyPair claves() throws Exception {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        return generador.generateKeyPair();
    }

    private static Date[] vigente() {
        return new Date[]{Date.from(Instant.now().minus(Duration.ofDays(1))),
                Date.from(Instant.now().plus(Duration.ofDays(365)))};
    }

    private static X509Certificate certificado(String titular, KeyPair claves, String emisor, PrivateKey claveEmisor,
                                               boolean esAc, int usos, Date[] vigencia) throws Exception {
        JcaX509v3CertificateBuilder constructor = new JcaX509v3CertificateBuilder(
                new X500Name(emisor), BigInteger.valueOf(SERIE.incrementAndGet()),
                vigencia[0], vigencia[1], new X500Name(titular), claves.getPublic());
        constructor.addExtension(Extension.basicConstraints, true, new BasicConstraints(esAc));
        constructor.addExtension(Extension.keyUsage, true, new KeyUsage(usos));
        X509CertificateHolder titularFirmado = constructor.build(
                new JcaContentSignerBuilder("SHA256withRSA").build(claveEmisor));
        return new JcaX509CertificateConverter().getCertificate(titularFirmado);
    }
}
