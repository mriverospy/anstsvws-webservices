package py.gov.mitic.antsv.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/** Dato 10 del payload: resultado final del examen (RF.OT7.2). */
@Getter
@RequiredArgsConstructor
public enum ResultadoExamenEnum {

    APTO("APTO", "Apto"),
    APTO_CON_RESTRICCIONES("APTO_CON_RESTRICCIONES", "Apto con restricciones"),
    NO_APTO("NO_APTO", "No apto");

    private final String codigo;
    private final String descripcion;

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    @JsonCreator
    public static ResultadoExamenEnum desdeCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(e -> e.codigo.equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Resultado invalido: " + codigo));
    }

    public boolean requiereRestricciones() {
        return this == APTO_CON_RESTRICCIONES;
    }
}
