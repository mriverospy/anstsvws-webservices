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
@Schema(name = "NacionalidadResponseDTO", description = "Nacionalidad vigente y pais asociado")
public class NacionalidadResponseDTO implements Serializable {
    @Schema(description = "Identificador interno de la nacionalidad", example = "1")
    private Integer idNacionalidad;

    @Schema(description = "Valor que se envia en evaluadoNacionalidad", example = "PARAGUAYA")
    private String descripcion;

    @Schema(description = "Identificador interno del pais", example = "1")
    private Integer idPais;

    @Schema(description = "Nombre del pais", example = "PARAGUAY")
    private String descripcionPais;
}
