package py.gov.mitic.antsv.exceptions;

import py.gov.mitic.antsv.enums.CodigoErrorEnum;

public class RecursoDuplicadoException extends AntsvException {

    public RecursoDuplicadoException(String mensaje) {
        super(CodigoErrorEnum.CONFLICTO, mensaje);
    }

    public RecursoDuplicadoException(String recurso, String campo, Object valor) {
        super(CodigoErrorEnum.CONFLICTO,
                String.format("Ya existe %s con %s = %s", recurso, campo, valor));
    }
}
