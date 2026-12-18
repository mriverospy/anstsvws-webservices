package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * El pais se expone aplanado ({@code idPais} + {@code descripcionPais}) para no
 * arrastrar la entidad completa ni forzar la carga de la relacion LAZY.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "DepartamentoResponseDTO", description = "Departamento del catalogo geografico")
public class DepartamentoResponseDTO implements Serializable {

    @Schema(description = "Identificador del departamento", example = "11")
    private Integer idDepartamento;

    @Schema(description = "Nombre del departamento", example = "CENTRAL")
    private String descripcion;

    @Schema(description = "Identificador del pais", example = "1")
    private Integer idPais;

    @Schema(description = "Nombre del pais", example = "PARAGUAY")
    private String descripcionPais;

    @Schema(description = "Codigo que transmiten los equipos psicofisicos", example = "11")
    private String codigoDepartamento;

    @Schema(description = "Codigo del catalogo estadistico oficial", example = "11")
    private String codigoDgeecIne;
}
