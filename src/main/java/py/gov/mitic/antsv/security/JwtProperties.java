package py.gov.mitic.antsv.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Mapea las propiedades {@code antsv.security.jwt.*}.
 *
 * <p>El {@code secret} va en Base64 y debe decodificar a 32 bytes o mas
 * (requisito de HS256). Generar uno con {@code openssl rand -base64 48}.</p>
 */
@ConfigurationProperties(prefix = "antsv.security.jwt")
public record JwtProperties(

        String secret,

        /** Validez del access token en milisegundos. */
        @DefaultValue("3600000") long expirationMs,

        /** Validez del refresh token en milisegundos. */
        @DefaultValue("86400000") long refreshExpirationMs,

        /** Emisor: se firma y se exige al validar. */
        @DefaultValue("antsv") String issuer
) {

    public long expiracionSegundos() {
        return expirationMs / 1000;
    }

    public long refreshExpiracionSegundos() {
        return refreshExpirationMs / 1000;
    }
}
