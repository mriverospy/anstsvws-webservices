package py.gov.mitic.antsv.dto.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Envoltorio estandar de respuesta exitosa. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta estandar de la API")
public class ApiResponse<T> {

    @Schema(description = "Indica si la operacion fue exitosa", example = "true")
    private boolean exito;

    @Schema(description = "Mensaje descriptivo", example = "Operacion realizada correctamente")
    private String mensaje;

    @Schema(description = "Contenido de la respuesta")
    private T datos;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Momento de la respuesta")
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> ok(T datos) {
        return ok(datos, "Operacion realizada correctamente");
    }

    public static <T> ApiResponse<T> ok(T datos, String mensaje) {
        return ApiResponse.<T>builder()
                .exito(true)
                .mensaje(mensaje)
                .datos(datos)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
