package py.gov.mitic.antsv.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum TipoDocumentoEnum {

    CEDULA("CI", "Cedula de Identidad"),
    RUC("RUC", "Registro Unico del Contribuyente"),
    PASAPORTE("PAS", "Pasaporte"),
    CEDULA_EXTRANJERA("CIE", "Cedula de Identidad Extranjera");

    private final String codigo;
    private final String descripcion;

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    @JsonCreator
    public static TipoDocumentoEnum desdeCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(e -> e.codigo.equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo de documento invalido: " + codigo));
    }
}
