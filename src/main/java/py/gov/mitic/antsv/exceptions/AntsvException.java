package py.gov.mitic.antsv.exceptions;

import lombok.Getter;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;

/** Excepcion base de la aplicacion. */
@Getter
public abstract class AntsvException extends RuntimeException {

    private final CodigoErrorEnum codigoError;

    protected AntsvException(CodigoErrorEnum codigoError, String mensaje) {
        super(mensaje);
        this.codigoError = codigoError;
    }

    protected AntsvException(CodigoErrorEnum codigoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = codigoError;
    }
}
