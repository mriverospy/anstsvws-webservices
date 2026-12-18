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
@Schema(name = "PaisResponseDTO", description = "Pais del catalogo geografico")
public class PaisResponseDTO implements Serializable {

    @Schema(description = "Identificador del pais", example = "1")
    private Integer idPais;

    @Schema(description = "Nombre del pais", example = "PARAGUAY")
    private String descripcion;

    @Schema(description = "Gentilicio", example = "PARAGUAYA")
    private String gentilicio;
}
