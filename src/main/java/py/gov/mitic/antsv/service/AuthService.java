package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.dto.LoginRequestDTO;
import py.gov.mitic.antsv.dto.LoginResponseDTO;
import py.gov.mitic.antsv.dto.RefreshTokenRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioAutenticadoDTO;

/** Casos de uso de autenticacion. */
public interface AuthService {

    /** Valida credenciales y emite el par de tokens. */
    LoginResponseDTO login(LoginRequestDTO request);

    /** Emite un par nuevo a partir de un refresh token vigente y revoca el anterior. */
    LoginResponseDTO refrescar(RefreshTokenRequestDTO request);

    /** Invalida el access token en curso y, si viene, tambien el refresh token. */
    void logout(String headerAutorizacion, String refreshToken);

    /** Datos de la sesion en curso. */
    UsuarioAutenticadoDTO sesionActual();
}
