package py.gov.mitic.antsv.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;
import py.gov.mitic.antsv.security.AlmacenConfianzaFirma;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;

/**
 * Carga el almacen de confianza de firmas al arrancar.
 *
 * <p>Falla el arranque, en lugar de rechazar transmisiones despues, si el nivel es
 * {@code CONFIANZA} y no hay almacen o no tiene ninguna AC raiz: un error de
 * configuracion asi tiene que verse en el despliegue, no en el primer examen
 * rechazado.</p>
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(FirmaDigitalProperties.class)
public class FirmaDigitalConfig {

    private static final Duration AVISO_VENCIMIENTO = Duration.ofDays(90);

    @Bean
    public AlmacenConfianzaFirma almacenConfianzaFirma(FirmaDigitalProperties propiedades) {
        return cargar(propiedades);
    }

    static AlmacenConfianzaFirma cargar(FirmaDigitalProperties propiedades) {
        boolean exigeConfianza = propiedades.nivel() == NivelVerificacionFirmaEnum.CONFIANZA;

        if (propiedades.almacenConfianza() == null) {
            if (exigeConfianza) {
                throw new IllegalStateException("antsv.firma-digital.nivel=CONFIANZA requiere configurar "
                        + "antsv.firma-digital.almacen-confianza con las AC aceptadas");
            }
            log.warn("Firma del PDF verificada hasta el nivel {}: no se valida el certificado del firmante",
                    propiedades.nivel());
            return AlmacenConfianzaFirma.vacio();
        }

        if (!propiedades.almacenConfianza().exists()) {
            throw new IllegalStateException("No se encontro el almacen de confianza de firmas "
                    + propiedades.almacenConfianza().getDescription());
        }

        AlmacenConfianzaFirma almacen;
        try (InputStream entrada = propiedades.almacenConfianza().getInputStream()) {
            KeyStore keyStore = KeyStore.getInstance(propiedades.tipoAlmacen());
            keyStore.load(entrada, propiedades.claveAlmacen() == null
                    ? null : propiedades.claveAlmacen().toCharArray());
            almacen = AlmacenConfianzaFirma.desde(keyStore);
        } catch (IOException | GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo leer el almacen de confianza de firmas "
                    + propiedades.almacenConfianza().getDescription() + ": " + ex.getMessage(), ex);
        }

        if (exigeConfianza && almacen.sinRaices()) {
            throw new IllegalStateException("El almacen de confianza de firmas no tiene ninguna AC raiz "
                    + "(certificado autofirmado)");
        }

        informar(almacen, propiedades.nivel());
        return almacen;
    }

    private static void informar(AlmacenConfianzaFirma almacen, NivelVerificacionFirmaEnum nivel) {
        log.info("Almacen de confianza de firmas: {} AC raiz y {} intermedias; nivel de verificacion {}",
                almacen.anclas().size(), almacen.intermedias().size(), nivel);

        Instant limite = Instant.now().plus(AVISO_VENCIMIENTO);
        almacen.anclas().forEach(ancla -> avisarVencimiento(ancla.getTrustedCert(), limite));
        almacen.intermedias().forEach(certificado -> avisarVencimiento(certificado, limite));
    }

    /** Una AC vencida hace rechazar toda firma que encadene a ella: mejor enterarse antes. */
    private static void avisarVencimiento(X509Certificate certificado, Instant limite) {
        Instant vence = certificado.getNotAfter().toInstant();
        if (vence.isBefore(Instant.now())) {
            log.error("La AC {} del almacen de confianza de firmas vencio el {}",
                    certificado.getSubjectX500Principal().getName(), vence);
        } else if (vence.isBefore(limite)) {
            log.warn("La AC {} del almacen de confianza de firmas vence el {}",
                    certificado.getSubjectX500Principal().getName(), vence);
        }
    }
}
