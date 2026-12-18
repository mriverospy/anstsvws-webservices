package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Acuse de recibo de una transmision exitosa (RF.OT7.5).
 *
 * <p>El error no usa esta clase: lo produce {@code ManejadorGlobalExcepciones} con el
 * formato de {@code ErrorResponse}, que ya trae codigo, mensaje y detalle por campo.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"idRegistro", "codigoExamen", "fechaHoraRecepcion", "estadoProcesamiento"})
@Schema(name = "ConfirmacionRecepcionDTO", description = "Acuse de recibo de la transmision")
public class ConfirmacionRecepcionDTO implements Serializable {

    @Schema(description = "Identificador unico del registro almacenado en la ANTSV", example = "84213")
    private Long idRegistro;

    @Schema(description = "Codigo del examen tal como fue transmitido", example = "EPSM001-2026-0000123")
    private String codigoExamen;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Momento en que la ANTSV recibio la transmision", example = "2026-09-10T14:36:12")
    private LocalDateTime fechaHoraRecepcion;

    @Schema(description = "Estado del registro en la ANTSV", example = "VALIDADO")
    private EstadoProcesamientoEnum estadoProcesamiento;

    @Schema(description = "Descripcion legible del estado", example = "Validado")
    private String estadoDescripcion;

    @Schema(description = "SHA-256 del PDF almacenado, para que la EPSM concilie su copia")
    private String hashDocumento;
}
