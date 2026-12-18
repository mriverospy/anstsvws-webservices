package py.gov.mitic.antsv.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;
import py.gov.mitic.antsv.dto.common.FiltroBaseRequest;
import py.gov.mitic.antsv.enums.EstadoEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PLANTILLA DE DTO DE FILTRO (query params).
 * <p>
 * Todos los campos son opcionales: la Specification arma el WHERE solo con los informados.
 * Se recibe con {@code @ModelAttribute}, no con {@code @RequestBody}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "DummyFiltroDTO", description = "Plantilla de filtros de busqueda")
public class DummyFiltroDTO extends FiltroBaseRequest implements Serializable {

    @Schema(description = "Codigo exacto", example = "DUM-001")
    private String codigo;

    @Schema(description = "Texto contenido en la descripcion (LIKE, sin distinguir mayusculas)", example = "ejemplo")
    private String descripcion;

    @Schema(description = "Estado del registro", example = "ACTIVO")
    private EstadoEnum estado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Vigencia desde (inclusive)", example = "2026-01-01")
    private LocalDate fechaDesde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Vigencia hasta (inclusive)", example = "2026-12-31")
    private LocalDate fechaHasta;

    @Schema(description = "Monto minimo", example = "0")
    private BigDecimal montoMinimo;

    @Schema(description = "Monto maximo", example = "9999999")
    private BigDecimal montoMaximo;

    @Schema(description = "Busqueda libre sobre codigo y descripcion", example = "dum")
    private String busqueda;
}
