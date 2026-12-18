package py.gov.mitic.antsv.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultadoPsicofisicoRequestDTOTest {
    @Test
    void exigeDatosDelDocumentoYValidaContenidoDeAdjuntos() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        ResultadoPsicofisicoRequestDTO request = ResultadoPsicofisicoRequestDTO.builder()
                .evaluadoNacionalidad(" ")
                .codigoDepartamento(" ")
                .codigoDistrito(" ")
                .urlDocumento(" ")
                .fotografiaEvaluado(new ArchivoAdjuntoDTO())
                .build();
        Set<String> campos = validator.validate(request).stream()
                .map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
        assertTrue(campos.containsAll(Set.of("evaluadoFechaNacimiento", "evaluadoNacionalidad",
                "codigoDepartamento", "codigoDistrito", "urlDocumento", "firmaEvaluado",
                "firmaEvaluador", "fotografiaEvaluado.contenidoBase64", "pdfResultado")));
    }
}
