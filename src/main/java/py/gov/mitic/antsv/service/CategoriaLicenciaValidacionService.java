package py.gov.mitic.antsv.service;

/**
 * Verifica que el codigo de categoria de licencia transmitido exista y este activo
 * en la tabla {@code categoria_licencia}.
 */
public interface CategoriaLicenciaValidacionService {

    /**
     * @param codigo codigo tal como llego en el payload
     * @return el codigo tal como esta en el catalogo (sin espacios, en mayusculas),
     *         que es el que se debe guardar
     * @throws py.gov.mitic.antsv.exceptions.NegocioException si el codigo no esta en el
     *         catalogo, esta dado de baja o el catalogo esta vacio (se responde 422)
     */
    String validar(String codigo);
}
