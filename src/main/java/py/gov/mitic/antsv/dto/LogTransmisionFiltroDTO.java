package py.gov.mitic.antsv.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;
import py.gov.mitic.antsv.dto.common.FiltroBaseRequest;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "LogTransmisionFiltroDTO", description = "Filtros del log de transmisiones")
public class LogTransmisionFiltroDTO extends FiltroBaseRequest implements Serializable {

    @Schema(description = "Codigo de la EPSM", example = "EPSM-0012")
    private String codigoEpsm;

    @Schema(description = "Codigo del equipo", example = "RNME-EQ-00345")
    private String codigoEquipoRnme;

    @Schema(description = "Solo exitosos o solo fallidos", example = "false")
    private Boolean exito;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Desde esta fecha, inclusive", example = "2026-09-01")
    private LocalDate fechaDesde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Hasta esta fecha, inclusive", example = "2026-09-30")
    private LocalDate fechaHasta;
}
