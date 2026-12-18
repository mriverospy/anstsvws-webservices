package py.gov.mitic.antsv.exceptions;

import py.gov.mitic.antsv.enums.CodigoErrorEnum;

/** Regla de negocio incumplida. Se traduce a HTTP 422. */
public class NegocioException extends AntsvException {

    public NegocioException(String mensaje) {
        super(CodigoErrorEnum.REGLA_NEGOCIO, mensaje);
    }

    public NegocioException(String mensaje, Throwable causa) {
        super(CodigoErrorEnum.REGLA_NEGOCIO, mensaje, causa);
    }
}
