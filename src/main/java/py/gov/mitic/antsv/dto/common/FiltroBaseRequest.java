package py.gov.mitic.antsv.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/** Parametros comunes de paginacion y orden. Extender en los filtros concretos. */
@Data
@Schema(name = "FiltroBaseRequest", description = "Parametros de paginacion y ordenamiento")
public class FiltroBaseRequest {

    @Min(value = 0, message = "La pagina no puede ser negativa")
    @Schema(description = "Numero de pagina (base 0)", example = "0", defaultValue = "0")
    private Integer pagina = 0;

    @Min(value = 1, message = "El tamanio minimo es 1")
    @Max(value = 100, message = "El tamanio maximo es 100")
    @Schema(description = "Cantidad de registros por pagina", example = "20", defaultValue = "20")
    private Integer tamanio = 20;

    @Schema(description = "Campo por el cual ordenar", example = "id")
    private String ordenarPor = "id";

    @Schema(description = "Direccion del orden", example = "ASC", allowableValues = {"ASC", "DESC"})
    private String direccion = "ASC";
}
