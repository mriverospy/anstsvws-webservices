package py.gov.mitic.antsv.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;
import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;

/**
 * Verificacion de la firma electronica del PDF del resultado.
 *
 * <pre>
 * antsv.firma-digital.nivel=CONFIANZA
 * antsv.firma-digital.almacen-confianza=classpath:firma/almacen-confianza.p12
 * antsv.firma-digital.tipo-almacen=PKCS12
 * antsv.firma-digital.clave-almacen=${ANTSV_FIRMA_CLAVE_ALMACEN}
 * </pre>
 *
 * @param nivel            hasta donde se verifica la firma (por defecto {@code CONFIANZA})
 * @param almacenConfianza keystore con las AC raiz e intermedias aceptadas; obligatorio
 *                         con nivel {@code CONFIANZA}. Acepta {@code classpath:} y {@code file:}
 * @param tipoAlmacen      {@code PKCS12} (por defecto) o {@code JKS}
 * @param claveAlmacen     clave del keystore; conviene tomarla de una variable de entorno
 */
@ConfigurationProperties(prefix = "antsv.firma-digital")
public record FirmaDigitalProperties(
        @DefaultValue("CONFIANZA") NivelVerificacionFirmaEnum nivel,
        Resource almacenConfianza,
        @DefaultValue("PKCS12") String tipoAlmacen,
        String claveAlmacen) {
}
