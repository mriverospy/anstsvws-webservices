package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "RefreshTokenRequestDTO", description = "Refresh token emitido en el login")
public class RefreshTokenRequestDTO implements Serializable {

    @NotBlank(message = "El refresh token es obligatorio")
    @Schema(description = "Refresh token vigente", requiredMode = Schema.RequiredMode.REQUIRED)
    private String refreshToken;
}
