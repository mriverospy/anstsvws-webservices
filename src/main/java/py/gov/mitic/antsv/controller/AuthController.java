package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import py.gov.mitic.antsv.dto.LoginRequestDTO;
import py.gov.mitic.antsv.dto.LoginResponseDTO;
import py.gov.mitic.antsv.dto.RefreshTokenRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioAutenticadoDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.service.AuthService;

/**
 * Endpoints de sesion.
 *
 * <p>{@code /auth/login}, {@code /auth/refresh} y {@code /auth/logout} son publicos
 * (ver {@code antsv.security.public-paths}); {@code /auth/me} exige token valido.</p>
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Login, renovacion y cierre de sesion")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Autenticarse y obtener el par de tokens",
            security = {})
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request) {

        return ResponseEntity.ok(
                ApiResponse.ok(authService.login(request), "Autenticacion exitosa"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el access token usando el refresh token",
            description = "El refresh token enviado queda invalidado: siempre se devuelve uno nuevo.",
            security = {})
    public ResponseEntity<ApiResponse<LoginResponseDTO>> refrescar(
            @Valid @RequestBody RefreshTokenRequestDTO request) {

        return ResponseEntity.ok(
                ApiResponse.ok(authService.refrescar(request), "Sesion renovada"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar la sesion e invalidar los tokens",
            description = "El refresh token es opcional; si se envia, tambien se invalida.")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String headerAutorizacion,
            @RequestBody(required = false) RefreshTokenRequestDTO request) {

        authService.logout(headerAutorizacion,
                request == null ? null : request.getRefreshToken());

        return ResponseEntity.ok(ApiResponse.<Void>ok(null, "Sesion cerrada"));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Datos, roles y permisos de la sesion en curso")
    public ResponseEntity<ApiResponse<UsuarioAutenticadoDTO>> sesionActual() {
        return ResponseEntity.ok(ApiResponse.ok(authService.sesionActual()));
    }
}
