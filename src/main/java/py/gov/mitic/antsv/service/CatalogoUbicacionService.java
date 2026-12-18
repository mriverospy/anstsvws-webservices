package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.dto.CiudadResponseDTO;
import py.gov.mitic.antsv.dto.DepartamentoResponseDTO;
import py.gov.mitic.antsv.dto.PaisResponseDTO;
import py.gov.mitic.antsv.dto.NacionalidadResponseDTO;
import py.gov.mitic.antsv.util.CodigoUbicacionUtil;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lectura del catalogo geografico y provision de los codigos vigentes al validador
 * de recepcion.
 *
 * <p>Esta es una interfaz aparte de {@link UbicacionValidacionService} por una razon
 * concreta de Spring: {@code @Cacheable} funciona por proxy, asi que una llamada
 * desde dentro del mismo bean no pasa por el cache. Si el validador cargara su
 * propio cache, cada recepcion iria a la base igual.</p>
 */
public interface CatalogoUbicacionService {

    List<PaisResponseDTO> listarPaises();

    List<NacionalidadResponseDTO> listarNacionalidades();

    /** @param idPais opcional; si es nulo devuelve todos los departamentos. */
    List<DepartamentoResponseDTO> listarDepartamentos(Integer idPais);

    List<CiudadResponseDTO> listarCiudades(Integer idDepartamento);

    /** Fotografia cacheada de los codigos validos. */
    CodigosUbicacion codigosVigentes();

    /** Invalida el cache; se llama despues de recargar el catalogo. */
    void refrescarCache();

    /**
     * Codigos validos ya normalizados, listos para comparar en memoria.
     *
     * <p>Se cachea como un unico objeto: una sola entrada y una sola carga, en vez
     * de una consulta por cada codigo recibido.</p>
     *
     * @param departamentos           codigos de departamento validos
     * @param distritosPorDepartamento codigos de distrito validos, agrupados por su
     *                                departamento
     * @param distritos               todos los codigos de distrito, sin importar el
     *                                departamento: sirve para distinguir "no existe"
     *                                de "existe pero en otro departamento"
     */
    record CodigosUbicacion(Set<String> departamentos,
                            Map<String, Set<String>> distritosPorDepartamento,
                            Set<String> distritos) implements Serializable {

        public boolean departamentoValido(String codigo) {
            String normalizado = CodigoUbicacionUtil.normalizar(codigo);
            return normalizado != null && departamentos.contains(normalizado);
        }

        public boolean distritoExiste(String codigo) {
            String normalizado = CodigoUbicacionUtil.normalizar(codigo);
            return normalizado != null && distritos.contains(normalizado);
        }

        public boolean distritoPerteneceA(String codigoDistrito, String codigoDepartamento) {
            String distrito = CodigoUbicacionUtil.normalizar(codigoDistrito);
            String departamento = CodigoUbicacionUtil.normalizar(codigoDepartamento);
            if (distrito == null || departamento == null) {
                return false;
            }
            return distritosPorDepartamento
                    .getOrDefault(departamento, Set.of())
                    .contains(distrito);
        }

        public boolean estaVacio() {
            return departamentos.isEmpty() && distritos.isEmpty();
        }
    }
}
