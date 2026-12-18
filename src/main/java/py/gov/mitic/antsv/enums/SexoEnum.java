package py.gov.mitic.antsv.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/** Dato 7 del payload de transmision (RF.OT7.2). */
@Getter
@RequiredArgsConstructor
public enum SexoEnum {

    MASCULINO("M", "Masculino"),
    FEMENINO("F", "Femenino"),
    NO_ESPECIFICA("X", "No especifica");

    private final String codigo;
    private final String descripcion;

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    /** Acepta tanto el codigo ({@code M}) como el nombre ({@code MASCULINO}). */
    @JsonCreator
    public static SexoEnum desdeCodigo(String valor) {
        return Arrays.stream(values())
                .filter(e -> e.codigo.equalsIgnoreCase(valor) || e.name().equalsIgnoreCase(valor))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sexo invalido: " + valor));
    }
}
