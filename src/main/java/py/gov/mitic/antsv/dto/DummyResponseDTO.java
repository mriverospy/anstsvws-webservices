package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * PLANTILLA DE DTO DE SALIDA.
 * <p>
 * Nunca exponer entidades JPA directamente: se filtra aca lo que el cliente puede ver.
 * Los campos de auditoria son de solo lectura.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"id", "codigo", "descripcion", "estado", "monto", "fechaVigencia"})
@Schema(name = "DummyResponseDTO", description = "Plantilla de DTO de salida")
public class DummyResponseDTO implements Serializable {

    @Schema(description = "Identificador del registro", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Codigo unico", example = "DUM-001")
    private String codigo;

    @Schema(description = "Descripcion", example = "Registro de ejemplo")
    private String descripcion;

    @Schema(description = "Monto", example = "1500000.00")
    private BigDecimal monto;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Schema(description = "Fecha de vigencia", example = "2026-01-31")
    private LocalDate fechaVigencia;

    @Schema(description = "Tipo de documento", example = "CI")
    private TipoDocumentoEnum tipoDocumento;

    @Schema(description = "Estado del registro", example = "ACTIVO")
    private EstadoEnum estado;

    /** Campo derivado: se calcula en el mapper, no existe en la entidad. */
    @Schema(description = "Descripcion legible del estado", example = "Activo")
    private String estadoDescripcion;

    @JsonProperty("nro_documento")
    @Schema(description = "Numero de documento enmascarado", example = "****567")
    private String numeroDocumento;

    @Schema(description = "Detalles asociados")
    private List<DetalleDummyResponseDTO> detalles;

    // ---------------- Auditoria ----------------
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Fecha de creacion", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaCreacion;

    @Schema(description = "Usuario que creo el registro", accessMode = Schema.AccessMode.READ_ONLY)
    private String usuarioCreacion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Fecha de ultima modificacion", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaModificacion;

    @Schema(description = "Usuario de ultima modificacion", accessMode = Schema.AccessMode.READ_ONLY)
    private String usuarioModificacion;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "DetalleDummyResponseDTO")
    public static class DetalleDummyResponseDTO implements Serializable {
        private Long id;
        private String item;
        private BigDecimal valor;
    }
}
