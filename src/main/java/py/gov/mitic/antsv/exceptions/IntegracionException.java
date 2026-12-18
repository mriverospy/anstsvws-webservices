package py.gov.mitic.antsv.exceptions;

import lombok.Getter;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;

/** Falla al invocar un sistema externo. */
@Getter
public class IntegracionException extends AntsvException {

    private final String servicio;

    public IntegracionException(String servicio, String mensaje) {
        super(CodigoErrorEnum.INTEGRACION, mensaje);
        this.servicio = servicio;
    }

    public IntegracionException(String servicio, String mensaje, Throwable causa) {
        super(CodigoErrorEnum.INTEGRACION, mensaje, causa);
        this.servicio = servicio;
    }
}
