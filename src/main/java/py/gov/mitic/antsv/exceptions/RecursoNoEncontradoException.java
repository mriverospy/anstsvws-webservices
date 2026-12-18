package py.gov.mitic.antsv.exceptions;

import py.gov.mitic.antsv.enums.CodigoErrorEnum;

public class RecursoNoEncontradoException extends AntsvException {

    public RecursoNoEncontradoException(String mensaje) {
        super(CodigoErrorEnum.NO_ENCONTRADO, mensaje);
    }

    public RecursoNoEncontradoException(String recurso, Object identificador) {
        super(CodigoErrorEnum.NO_ENCONTRADO,
                String.format("%s no encontrado con identificador: %s", recurso, identificador));
    }
}
