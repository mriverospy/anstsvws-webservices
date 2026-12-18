package py.gov.mitic.antsv.integration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PLANTILLA DE DTO DE INTEGRACION.
 * Refleja el contrato del sistema externo, no el nuestro: se traduce en el service.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DummyExternoResponse implements Serializable {

    @JsonProperty("id")
    private String idExterno;

    @JsonProperty("full_name")
    private String nombreCompleto;

    @JsonProperty("document_number")
    private String numeroDocumento;

    @JsonProperty("status")
    private String estado;
}
