package py.gov.mitic.antsv.dto.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ErrorResponse", description = "Estructura estandar de error")
public class ErrorResponse {

    @Builder.Default
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    @Schema(description = "Codigo HTTP", example = "400")
    private Integer estado;

    @Schema(description = "Frase del codigo HTTP", example = "Bad Request")
    private String error;

    @Schema(description = "Codigo interno del error", example = "ANTSV-400")
    private String codigo;

    @Schema(description = "Mensaje para el usuario")
    private String mensaje;

    @Schema(description = "URI de la peticion")
    private String ruta;

    @Schema(description = "Errores por campo, si aplica")
    private List<DetalleCampo> detalles;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "DetalleCampo")
    public static class DetalleCampo {
        private String campo;
        private String mensaje;
        private Object valorRechazado;
    }
}
