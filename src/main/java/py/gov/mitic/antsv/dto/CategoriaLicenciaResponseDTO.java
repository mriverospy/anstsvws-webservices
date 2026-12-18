package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CategoriaLicenciaResponseDTO", description = "Categoria de licencia de conducir")
public class CategoriaLicenciaResponseDTO implements Serializable {

    @Schema(description = "Codigo que se transmite en codigoCategoriaLicencia", example = "PAR")
    private String codigo;

    @Schema(description = "Descripcion de la categoria", example = "Particular")
    private String descripcion;
}
