package py.gov.mitic.antsv.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Acceso al usuario autenticado desde services y controllers, sin tener que
 * inyectar el {@code SecurityContextHolder} en todos lados.
 *
 * <pre>
 * Long id = UsuarioActual.id().orElseThrow();
 * </pre>
 */
public final class UsuarioActual {

    public static Optional<UsuarioPrincipal> principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            return Optional.empty();
        }
        return Optional.of(principal);
    }

    public static Optional<Long> id() {
        return principal().map(UsuarioPrincipal::getId);
    }

    public static Optional<String> username() {
        return principal().map(UsuarioPrincipal::getUsername);
    }

    public static boolean tienePermiso(String codigoPermiso) {
        return principal()
                .map(p -> p.getPermisos().contains(codigoPermiso))
                .orElse(false);
    }

    private UsuarioActual() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
