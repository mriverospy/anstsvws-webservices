package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Par de tokens emitido en el login y en el refresh, mas los datos de la sesion. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"tipo", "accessToken", "refreshToken", "expiraEn", "usuario"})
@Schema(name = "LoginResponseDTO", description = "Tokens emitidos tras autenticarse")
public class LoginResponseDTO implements Serializable {

    @Builder.Default
    @Schema(description = "Esquema con el que se envia el access token", example = "Bearer")
    private String tipo = "Bearer";

    @Schema(description = "Token de acceso, va en el header Authorization")
    private String accessToken;

    @Schema(description = "Token para renovar el acceso en /auth/refresh")
    private String refreshToken;

    @Schema(description = "Segundos de validez del access token", example = "3600")
    private Long expiraEn;

    @Schema(description = "Segundos de validez del refresh token", example = "86400")
    private Long refreshExpiraEn;

    @Schema(description = "Datos del usuario autenticado")
    private UsuarioAutenticadoDTO usuario;
}
