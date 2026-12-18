package py.gov.mitic.antsv.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import py.gov.mitic.antsv.util.Constantes;

import java.io.IOException;

/**
 * Lee el header {@code Authorization: Bearer <token>}, lo valida y deja al usuario
 * autenticado en el {@code SecurityContext}.
 *
 * <p>No corta la cadena cuando el token falla: se limita a no autenticar y deja que
 * la peticion siga. Si el recurso requeria autenticacion, quien responde es
 * {@link PuntoEntradaNoAutorizado} con el 401 en el formato estandar de la API.</p>
 *
 * <p>Los roles y permisos se releen de la base en cada request (a traves de
 * {@link UsuarioDetallesService}) en lugar de tomarse de los claims. Cuesta una
 * consulta, pero permite que dar de baja un usuario o quitarle un permiso tenga
 * efecto inmediato en vez de esperar a que venza el token.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UsuarioDetallesService usuarioDetallesService;
    private final TokensRevocados tokensRevocados;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String token = tokenProvider.extraerDeHeader(request.getHeader(Constantes.HEADER_AUTORIZACION));

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            autenticar(token, request);
        }

        filterChain.doFilter(request, response);
    }

    private void autenticar(String token, HttpServletRequest request) {
        try {
            Claims claims = tokenProvider.validar(token, TipoTokenEnum.ACCESO);

            if (tokensRevocados.estaRevocado(claims)) {
                log.debug("Token revocado por logout: usuario={}", claims.getSubject());
                return;
            }

            UsuarioPrincipal principal =
                    (UsuarioPrincipal) usuarioDetallesService.loadUserByUsername(claims.getSubject());

            if (!principal.isEnabled()) {
                log.debug("Usuario inactivo: {}", principal.getUsername());
                return;
            }

            UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
                    principal, null, principal.getAuthorities());
            autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(autenticacion);

        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            log.debug("No se autentico la peticion a {}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
        } catch (Exception ex) {
            log.error("Error inesperado al procesar el token de {}", request.getRequestURI(), ex);
            SecurityContextHolder.clearContext();
        }
    }
}
