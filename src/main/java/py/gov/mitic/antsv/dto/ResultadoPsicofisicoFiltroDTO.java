package py.gov.mitic.antsv.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;
import py.gov.mitic.antsv.dto.common.FiltroBaseRequest;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;

import java.io.Serializable;
import java.time.LocalDate;

/** Filtros de busqueda de resultados. Se recibe con {@code @ModelAttribute}. */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "ResultadoPsicofisicoFiltroDTO", description = "Filtros de busqueda")
public class ResultadoPsicofisicoFiltroDTO extends FiltroBaseRequest implements Serializable {

    @Schema(description = "Codigo de la EPSM", example = "EPSM-0012")
    private String codigoEpsm;

    @Schema(description = "Codigo del equipo en el RNME", example = "RNME-EQ-00345")
    private String codigoEquipoRnme;

    @Schema(description = "Codigo del examen", example = "EPSM001-2026-0000123")
    private String codigoExamen;

    @Schema(description = "Documento del evaluado", example = "4567890")
    private String evaluadoNroDocumento;

    @Schema(description = "Texto contenido en el nombre del evaluado", example = "gonzalez")
    private String evaluadoNombre;

    @Schema(description = "Resultado final", example = "NO_APTO")
    private ResultadoExamenEnum resultadoFinal;

    @Schema(description = "Estado de procesamiento", example = "VALIDADO")
    private EstadoProcesamientoEnum estadoProcesamiento;

    @Schema(description = "Departamento del domicilio del evaluado", example = "11")
    private String codigoDepartamento;

    @Schema(description = "Distrito del domicilio del evaluado", example = "1101")
    private String codigoDistrito;

    @Schema(description = "Departamento donde opera el equipo", example = "11")
    private String codigoDepartamentoEquipo;

    @Schema(description = "Distrito donde opera el equipo", example = "1101")
    private String codigoDistritoEquipo;

    @Schema(description = "Categoria de licencia", example = "B1")
    private String codigoCategoriaLicencia;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Examenes desde esta fecha, inclusive", example = "2026-09-01")
    private LocalDate fechaDesde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Examenes hasta esta fecha, inclusive", example = "2026-09-30")
    private LocalDate fechaHasta;
}
