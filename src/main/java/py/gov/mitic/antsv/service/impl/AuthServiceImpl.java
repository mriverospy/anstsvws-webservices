package py.gov.mitic.antsv.service.impl;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.dto.LoginRequestDTO;
import py.gov.mitic.antsv.dto.LoginResponseDTO;
import py.gov.mitic.antsv.dto.RefreshTokenRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioAutenticadoDTO;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.security.JwtTokenProvider;
import py.gov.mitic.antsv.security.TipoTokenEnum;
import py.gov.mitic.antsv.security.TokensRevocados;
import py.gov.mitic.antsv.security.UsuarioActual;
import py.gov.mitic.antsv.security.UsuarioDetallesService;
import py.gov.mitic.antsv.security.UsuarioPrincipal;
import py.gov.mitic.antsv.service.AuthService;
import py.gov.mitic.antsv.util.FechaUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UsuarioDetallesService usuarioDetallesService;
    private final UsuarioRepository usuarioRepository;
    private final TokensRevocados tokensRevocados;

    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {
        Authentication autenticacion;
        try {
            autenticacion = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (AuthenticationException ex) {
            // Mismo mensaje para usuario inexistente y clave incorrecta: no se le
            // confirma a nadie que un usuario existe.
            log.warn("Login fallido para '{}': {}", request.getUsername(), ex.getClass().getSimpleName());
            throw new BadCredentialsException("Usuario o clave incorrectos");
        }

        UsuarioPrincipal principal = (UsuarioPrincipal) autenticacion.getPrincipal();
        usuarioRepository.registrarUltimoAcceso(principal.getId(), FechaUtil.ahora());

        log.info("Login exitoso usuario={} roles={}", principal.getUsername(), principal.getRoles());
        return emitir(principal);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDTO refrescar(RefreshTokenRequestDTO request) {
        Claims claims = tokenProvider.validar(request.getRefreshToken(), TipoTokenEnum.REFRESCO);

        if (tokensRevocados.estaRevocado(claims)) {
            throw new BadCredentialsException("El refresh token ya fue invalidado");
        }

        UsuarioPrincipal principal = cargar(claims.getSubject());
        if (!principal.isEnabled()) {
            throw new DisabledException("El usuario se encuentra inactivo");
        }

        // Rotacion: el refresh usado no vuelve a servir. Si alguien lo reutiliza
        // (senal tipica de robo de token) queda rechazado por la lista negra.
        tokensRevocados.revocar(claims);

        log.info("Refresh de sesion usuario={}", principal.getUsername());
        return emitir(principal);
    }

    @Override
    public void logout(String headerAutorizacion, String refreshToken) {
        revocarSiEsValido(tokenProvider.extraerDeHeader(headerAutorizacion), TipoTokenEnum.ACCESO);
        revocarSiEsValido(refreshToken, TipoTokenEnum.REFRESCO);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioAutenticadoDTO sesionActual() {
        return UsuarioActual.principal()
                .map(UsuarioAutenticadoDTO::de)
                .orElseThrow(() -> new BadCredentialsException("No hay una sesion activa"));
    }

    // ------------------------------------------------------------------

    private LoginResponseDTO emitir(UsuarioPrincipal principal) {
        return LoginResponseDTO.builder()
                .accessToken(tokenProvider.generarAccessToken(principal))
                .refreshToken(tokenProvider.generarRefreshToken(principal))
                .expiraEn(tokenProvider.getExpiracionSegundos())
                .refreshExpiraEn(tokenProvider.getRefreshExpiracionSegundos())
                .usuario(UsuarioAutenticadoDTO.de(principal))
                .build();
    }

    private UsuarioPrincipal cargar(String username) {
        try {
            return (UsuarioPrincipal) usuarioDetallesService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            throw new BadCredentialsException("El usuario del token ya no existe", ex);
        }
    }

    /**
     * El logout no falla si el token ya vencio o vino mal armado: el efecto buscado
     * (que deje de servir) igual se cumple.
     */
    private void revocarSiEsValido(String token, TipoTokenEnum tipo) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            tokensRevocados.revocar(tokenProvider.validar(token, tipo));
        } catch (BadCredentialsException ex) {
            log.debug("Logout con token {} no utilizable: {}", tipo, ex.getMessage());
        }
    }
}
