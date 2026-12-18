package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Archivo que viaja embebido en el JSON, codificado en Base64.
 *
 * <p>Se eligio Base64 sobre multipart para que la transmision del examen sea una sola
 * llamada atomica: o entra el registro con su PDF firmado, o no entra nada. El costo es
 * un 33% mas de bytes en la red, aceptable para un PDF de pocos megas.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "ArchivoAdjuntoDTO", description = "Archivo codificado en Base64")
public class ArchivoAdjuntoDTO implements Serializable {

    @NotBlank(message = "El nombre del archivo es obligatorio")
    @Size(max = 255, message = "El nombre del archivo no puede superar los {max} caracteres")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$",
            message = "El nombre del archivo solo admite letras, numeros, punto, guion y guion bajo")
    @Schema(description = "Nombre original del archivo", example = "resultado-0000123.pdf",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombreArchivo;

    @NotBlank(message = "El tipo MIME es obligatorio")
    @Size(max = 100)
    @Schema(description = "Tipo MIME del contenido", example = "application/pdf",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoMime;

    @NotBlank(message = "El contenido del archivo es obligatorio")
    @Schema(description = "Contenido del archivo en Base64, sin el prefijo data:",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String contenidoBase64;

    @Size(min = 64, max = 64, message = "El hash SHA-256 debe tener 64 caracteres hexadecimales")
    @Pattern(regexp = "^$|^[a-fA-F0-9]{64}$", message = "El hash SHA-256 debe ser hexadecimal")
    @Schema(description = "SHA-256 del archivo en hexadecimal. Si se envia, el servidor lo verifica "
            + "y rechaza la transmision cuando no coincide.",
            example = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08")
    private String hashSha256;
}
