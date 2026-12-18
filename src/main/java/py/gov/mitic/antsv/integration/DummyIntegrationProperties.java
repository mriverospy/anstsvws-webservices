package py.gov.mitic.antsv.integration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Mapea {@code antsv.integracion.dummy.*}. */
@ConfigurationProperties(prefix = "antsv.integracion.dummy")
public record DummyIntegrationProperties(
        String baseUrl,
        String apiKey,
        int connectTimeoutMs,
        int readTimeoutMs
) {
}
