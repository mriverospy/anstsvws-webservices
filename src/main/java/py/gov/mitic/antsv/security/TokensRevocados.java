package py.gov.mitic.antsv.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Lista negra de tokens invalidados por logout.
 *
 * <p>Un JWT es autocontenido: mientras no expire sigue siendo valido aunque el
 * usuario haya cerrado sesion. Se registra el {@code jti} hasta el momento en que
 * el token vencia por si solo; despues de eso la entrada se descarta sola porque
 * el token ya no pasa la validacion de vigencia.</p>
 *
 * <p><b>Limitacion:</b> el registro vive en memoria del nodo. Con mas de una
 * instancia detras de un balanceador hay que moverlo a un almacen compartido
 * (Redis o una tabla {@code token_revocado}), respetando esta misma interfaz.</p>
 */
@Slf4j
@Component
public class TokensRevocados {

    private final Cache<String, Boolean> revocados = Caffeine.newBuilder()
            .maximumSize(50_000)
            .expireAfterWrite(Duration.ofDays(7))
            .build();

    /** Registra el {@code jti} del token para que deje de aceptarse. */
    public void revocar(Claims claims) {
        if (claims == null || claims.getId() == null) {
            return;
        }
        revocados.put(claims.getId(), Boolean.TRUE);
        log.debug("Token revocado jti={} usuario={}", claims.getId(), claims.getSubject());
    }

    public boolean estaRevocado(Claims claims) {
        return claims != null
                && claims.getId() != null
                && revocados.getIfPresent(claims.getId()) != null;
    }

    /** Cantidad aproximada de tokens en la lista negra. Util para monitoreo. */
    public long cantidad() {
        revocados.cleanUp();
        return revocados.estimatedSize();
    }
}
