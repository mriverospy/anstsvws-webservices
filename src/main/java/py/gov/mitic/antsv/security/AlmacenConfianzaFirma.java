package py.gov.mitic.antsv.security;

import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.cert.Certificate;
import java.security.cert.TrustAnchor;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Certificados de AC contra los que se valida el firmante del PDF del resultado.
 *
 * <p>Se carga una sola vez al arrancar ({@code FirmaDigitalConfig}) y es inmutable, asi
 * que se comparte entre hilos sin sincronizar.</p>
 *
 * <p>Los certificados autofirmados quedan como raices (anclas de confianza); el resto,
 * como intermedias. Tener las intermedias aca permite armar la cadena aunque el
 * firmador no las haya embebido en la firma, que es lo mas comun.</p>
 */
public final class AlmacenConfianzaFirma {

    private static final AlmacenConfianzaFirma VACIO = new AlmacenConfianzaFirma(Set.of(), List.of());

    private final Set<TrustAnchor> anclas;
    private final List<X509Certificate> intermedias;

    private AlmacenConfianzaFirma(Set<TrustAnchor> anclas, List<X509Certificate> intermedias) {
        this.anclas = Collections.unmodifiableSet(anclas);
        this.intermedias = Collections.unmodifiableList(intermedias);
    }

    /** Sin ninguna AC: solo sirve con niveles de verificacion que no llegan a la confianza. */
    public static AlmacenConfianzaFirma vacio() {
        return VACIO;
    }

    public static AlmacenConfianzaFirma desde(KeyStore almacen) throws KeyStoreException {
        List<X509Certificate> certificados = new ArrayList<>();
        for (String alias : Collections.list(almacen.aliases())) {
            Certificate certificado = almacen.getCertificate(alias);
            if (certificado instanceof X509Certificate x509) {
                certificados.add(x509);
            }
        }
        return de(certificados);
    }

    public static AlmacenConfianzaFirma de(Collection<X509Certificate> certificados) {
        Set<TrustAnchor> anclas = new HashSet<>();
        List<X509Certificate> intermedias = new ArrayList<>();
        for (X509Certificate certificado : certificados) {
            if (esAutofirmado(certificado)) {
                anclas.add(new TrustAnchor(certificado, null));
            } else {
                intermedias.add(certificado);
            }
        }
        return new AlmacenConfianzaFirma(anclas, intermedias);
    }

    public Set<TrustAnchor> anclas() {
        return anclas;
    }

    public List<X509Certificate> intermedias() {
        return intermedias;
    }

    public boolean sinRaices() {
        return anclas.isEmpty();
    }

    private static boolean esAutofirmado(X509Certificate certificado) {
        if (!certificado.getSubjectX500Principal().equals(certificado.getIssuerX500Principal())) {
            return false;
        }
        try {
            certificado.verify(certificado.getPublicKey());
            return true;
        } catch (GeneralSecurityException ex) {
            return false;
        }
    }
}
