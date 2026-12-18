package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.util.CodigoUbicacionUtil;
import py.gov.mitic.antsv.util.TextoUtil;

import java.io.Serializable;
import java.util.Map;

/**
 * Traduce los codigos de departamento y distrito a su descripcion, para mostrarlos
 * en las consultas.
 *
 * <p>Va en un bean propio por el mismo motivo que {@link CatalogoUbicacionService}:
 * {@code @Cacheable} funciona por proxy, asi que el cache tiene que vivir en un bean
 * distinto del que lo consume.</p>
 */
public interface NombreUbicacionService {

    /** Fotografia de nombres del catalogo, cacheada. Nunca devuelve {@code null}. */
    NombresUbicacion nombresVigentes();

    /**
     * Nombres indexados por codigo normalizado.
     *
     * @param departamentos codigo de departamento -> descripcion
     * @param distritos     codigo de departamento -> (codigo de distrito -> descripcion).
     *                      El distrito se busca dentro de su departamento porque su
     *                      codigo solo es unico ahi.
     */
    record NombresUbicacion(Map<String, String> departamentos,
                            Map<String, Map<String, String>> distritos) implements Serializable {

        public String departamento(String codigo) {
            String clave = normalizar(codigo);
            return clave == null ? null : departamentos.get(clave);
        }

        public String distrito(String codigoDepartamento, String codigoDistrito) {
            String depto = normalizar(codigoDepartamento);
            String distrito = normalizar(codigoDistrito);
            if (depto == null || distrito == null) {
                return null;
            }
            return distritos.getOrDefault(depto, Map.of()).get(distrito);
        }

        private static String normalizar(String codigo) {
            return TextoUtil.estaVacio(codigo) ? null : CodigoUbicacionUtil.normalizar(codigo);
        }
    }
}
