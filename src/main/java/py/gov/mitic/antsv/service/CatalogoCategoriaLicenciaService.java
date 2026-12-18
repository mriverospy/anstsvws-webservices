package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;

import java.util.List;

/**
 * Lectura cacheada del catalogo de categorias de licencia.
 *
 * <p>Esta separado de {@link CategoriaLicenciaValidacionService} a proposito:
 * {@code @Cacheable} funciona por proxy, asi que si el validador leyera su propio
 * cache la llamada interna no pasaria por el y cada recepcion iria a la base.</p>
 */
public interface CatalogoCategoriaLicenciaService {

    /** Categorias activas, ordenadas por codigo. Nunca {@code null}. */
    List<CategoriaLicenciaResponseDTO> listarVigentes();

    /** Invalida el cache; llamar despues de modificar la tabla. */
    void refrescarCache();
}
