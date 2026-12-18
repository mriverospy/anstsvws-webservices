package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "LoginRequestDTO", description = "Credenciales de acceso")
public class LoginRequestDTO implements Serializable {

    @NotBlank(message = "El usuario es obligatorio")
    @Size(max = 60, message = "El usuario no puede superar los {max} caracteres")
    @Schema(description = "Nombre de usuario", example = "admin",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "La clave es obligatoria")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "Clave de acceso", example = "Antsv2026!",
            requiredMode = Schema.RequiredMode.REQUIRED,
            accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;
}
