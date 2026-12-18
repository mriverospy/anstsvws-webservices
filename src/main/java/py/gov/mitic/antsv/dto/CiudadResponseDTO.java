package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Ciudad = distrito en la nomenclatura DGEEC/INE. El departamento se expone
 * aplanado por el mismo motivo que en {@link DepartamentoResponseDTO}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CiudadResponseDTO", description = "Ciudad o distrito del catalogo geografico")
public class CiudadResponseDTO implements Serializable {

    @Schema(description = "Identificador de la ciudad", example = "1101")
    private Integer idCiudad;

    @Schema(description = "Nombre de la ciudad", example = "AREGUA")
    private String descripcion;

    @Schema(description = "Identificador del departamento", example = "11")
    private Integer idDepartamento;

    @Schema(description = "Nombre del departamento", example = "CENTRAL")
    private String descripcionDepartamento;

    @Schema(description = "Codigo de distrito que transmiten los equipos", example = "1101")
    private String codigoCiudad;

    @Schema(description = "Codigo del catalogo estadistico oficial", example = "1101")
    private String codigoDgeecIne;
}
