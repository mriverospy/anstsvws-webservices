package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Entrada del log de transmisiones expuesta a las verificaciones de la ANTSV (RF.OT7.6). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "LogTransmisionResponseDTO", description = "Intento de transmision registrado")
public class LogTransmisionResponseDTO implements Serializable {

    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fechaHora;

    private String codigoEpsm;
    private String codigoEquipoRnme;
    private String codigoExamen;
    private String usuario;
    private String ipOrigen;

    @Schema(description = "Resultado de la validacion", example = "false")
    private Boolean exito;

    @Schema(description = "Codigo HTTP devuelto", example = "422")
    private Integer estadoHttp;

    @Schema(description = "Codigo interno del error", example = "ANTSV-422")
    private String codigoError;

    @Schema(description = "Respuesta emitida a la EPSM")
    private String mensaje;

    private Long resultadoId;
    private String hashPayload;
    private Long tamanioPayloadBytes;
    private Integer duracionMs;
}
