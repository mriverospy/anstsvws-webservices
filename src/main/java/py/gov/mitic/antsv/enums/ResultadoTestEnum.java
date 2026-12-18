package py.gov.mitic.antsv.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResultadoTestEnum {
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado");

    @JsonValue
    private final String valor;

    @JsonCreator
    public static ResultadoTestEnum desdeValor(String valor) {
        if (valor == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(r -> r.valor.equalsIgnoreCase(valor) || r.name().equalsIgnoreCase(valor))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Resultado de test invalido: " + valor));
    }
}