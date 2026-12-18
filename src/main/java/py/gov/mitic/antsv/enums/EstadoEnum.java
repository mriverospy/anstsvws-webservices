package py.gov.mitic.antsv.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum EstadoEnum {

    ACTIVO("ACTIVO", "Activo"),
    INACTIVO("INACTIVO", "Inactivo"),
    ANULADO("ANULADO", "Anulado"),
    PENDIENTE("PENDIENTE", "Pendiente");

    private final String codigo;
    private final String descripcion;

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    @JsonCreator
    public static EstadoEnum desdeCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(e -> e.codigo.equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Estado invalido: " + codigo));
    }
}
