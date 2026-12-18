package py.gov.mitic.antsv.integration.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import py.gov.mitic.antsv.exceptions.IntegracionException;
import py.gov.mitic.antsv.integration.DummyIntegrationProperties;
import py.gov.mitic.antsv.integration.dto.DummyExternoResponse;

import java.util.Optional;

/**
 * PLANTILLA DE CLIENTE DE INTEGRACION.
 * Toda excepcion del transporte se traduce a {@link IntegracionException}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DummyClient {

    private static final String SERVICIO = "API-DUMMY";

    private final RestTemplate restTemplate;
    private final DummyIntegrationProperties properties;

    public Optional<DummyExternoResponse> consultarPorDocumento(String documento) {
        String url = UriComponentsBuilder
                .fromHttpUrl(properties.baseUrl())
                .path("/v1/personas")
                .queryParam("documento", documento)
                .toUriString();

        try {
            ResponseEntity<DummyExternoResponse> respuesta = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(cabeceras()), DummyExternoResponse.class);

            if (respuesta.getStatusCode() == HttpStatus.NO_CONTENT) {
                return Optional.empty();
            }
            return Optional.ofNullable(respuesta.getBody());

        } catch (RestClientException ex) {
            log.error("Fallo la consulta a {} para documento {}", SERVICIO, documento, ex);
            throw new IntegracionException(SERVICIO,
                    "No fue posible consultar el servicio externo de personas", ex);
        }
    }

    private HttpHeaders cabeceras() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        if (properties.apiKey() != null && !properties.apiKey().isBlank()) {
            headers.set("X-API-Key", properties.apiKey());
        }
        return headers;
    }
}
