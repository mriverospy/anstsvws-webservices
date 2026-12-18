package py.gov.mitic.antsv.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CodigoErrorEnum {

    VALIDACION("ANTSV-400", "Error de validacion"),
    NO_AUTENTICADO("ANTSV-401", "No autenticado"),
    SIN_PERMISO("ANTSV-403", "Sin permisos suficientes"),
    NO_ENCONTRADO("ANTSV-404", "Recurso no encontrado"),
    CONFLICTO("ANTSV-409", "Conflicto con el estado actual del recurso"),
    REGLA_NEGOCIO("ANTSV-422", "Regla de negocio no cumplida"),
    INTEGRACION("ANTSV-502", "Error al comunicarse con un servicio externo"),
    INTERNO("ANTSV-500", "Error interno del servidor");

    private final String codigo;
    private final String descripcion;
}
