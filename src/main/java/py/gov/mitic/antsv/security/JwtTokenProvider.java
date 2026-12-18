package py.gov.mitic.antsv.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.util.Constantes;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Emision y validacion de tokens JWT (firma HS256 con clave simetrica).
 *
 * <p>Se emiten dos tokens por login:</p>
 * <ul>
 *   <li><b>access token</b> ({@code tipo=ACCESO}): viaja en cada request, vida corta.</li>
 *   <li><b>refresh token</b> ({@code tipo=REFRESCO}): solo sirve para pedir un access
 *       nuevo en {@code /auth/refresh}, vida larga.</li>
 * </ul>
 *
 * <p>Ambos llevan {@code jti} (identificador unico) para poder revocarlos en el
 * logout, e {@code issuer}, que se exige al validar.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    public static final String CLAIM_USUARIO_ID = "uid";
    public static final String CLAIM_NOMBRE = "nombre";
    public static final String CLAIM_TIPO = "tipo";

    private static final int LARGO_MINIMO_CLAVE = 32;

    private final JwtProperties jwtProperties;

    private SecretKey clave;

    @PostConstruct
    void inicializar() {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(jwtProperties.secret());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "antsv.security.jwt.secret debe estar codificado en Base64", ex);
        }
        if (bytes.length < LARGO_MINIMO_CLAVE) {
            throw new IllegalStateException(
                    "antsv.security.jwt.secret debe decodificar a por lo menos "
                            + LARGO_MINIMO_CLAVE + " bytes (HS256). Generar con: openssl rand -base64 48");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
    }

    // ------------------------------------------------------------------
    // Emision
    // ------------------------------------------------------------------

    public String generarAccessToken(UsuarioPrincipal principal) {
        return construir(principal, TipoTokenEnum.ACCESO, jwtProperties.expirationMs());
    }

    public String generarRefreshToken(UsuarioPrincipal principal) {
        return construir(principal, TipoTokenEnum.REFRESCO, jwtProperties.refreshExpirationMs());
    }

    private String construir(UsuarioPrincipal principal, TipoTokenEnum tipo, long duracionMs) {
        Instant ahora = Instant.now();

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(principal.getUsername())
                .issuer(jwtProperties.issuer())
                .claim(CLAIM_USUARIO_ID, principal.getId())
                .claim(CLAIM_NOMBRE, principal.getNombreCompleto())
                .claim(CLAIM_TIPO, tipo.name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusMillis(duracionMs)))
                .signWith(clave)
                .compact();
    }

    // ------------------------------------------------------------------
    // Validacion
    // ------------------------------------------------------------------

    /**
     * Valida firma, emisor, vigencia y tipo esperado.
     *
     * @return los claims del token
     * @throws BadCredentialsException si el token no sirve para lo que se pide
     */
    public Claims validar(String token, TipoTokenEnum tipoEsperado) {
        Claims claims = leerClaims(token);

        if (!tipoEsperado.name().equals(claims.get(CLAIM_TIPO, String.class))) {
            throw new BadCredentialsException("El token no es de tipo " + tipoEsperado);
        }
        return claims;
    }

    /** Version silenciosa de {@link #validar}: no lanza, solo informa. */
    public boolean esValido(String token, TipoTokenEnum tipoEsperado) {
        try {
            validar(token, tipoEsperado);
            return true;
        } catch (BadCredentialsException ex) {
            log.debug("Token rechazado: {}", ex.getMessage());
            return false;
        }
    }

    public String obtenerUsername(String token) {
        return leerClaims(token).getSubject();
    }

    public long getExpiracionSegundos() {
        return jwtProperties.expiracionSegundos();
    }

    public long getRefreshExpiracionSegundos() {
        return jwtProperties.refreshExpiracionSegundos();
    }

    /**
     * Devuelve el token sin el prefijo {@code Bearer }, o {@code null} si el header
     * no vino o no tiene el formato esperado.
     */
    public String extraerDeHeader(String headerAutorizacion) {
        if (headerAutorizacion == null || !headerAutorizacion.startsWith(Constantes.PREFIJO_BEARER)) {
            return null;
        }
        String token = headerAutorizacion.substring(Constantes.PREFIJO_BEARER.length()).trim();
        return token.isEmpty() ? null : token;
    }

    private Claims leerClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(jwtProperties.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new BadCredentialsException("El token expiro", ex);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Token invalido", ex);
        }
    }
}
