package py.gov.mitic.antsv.cache;

/**
 * Nombres de cache centralizados. Usar siempre estas constantes en
 * {@code @Cacheable}, {@code @CacheEvict} y {@code @CachePut}.
 */
public final class CacheNames {

    public static final String PARAMETROS = "parametros";
    public static final String CATALOGOS  = "catalogos";
    public static final String USUARIOS   = "usuarios";
    public static final String DUMMY      = "dummy";

    /**
     * Catalogo geografico: listados de pais / departamento / ciudad y la fotografia
     * de codigos validos que usa el validador de recepcion. Se invalida entero
     * cuando se recarga el catalogo.
     */
    public static final String UBICACIONES = "ubicaciones";

    /**
     * Categorias de licencia vigentes: las lee el validador de recepcion y el combo
     * del frontend. Se invalida con POST /api/v1/categorias-licencia/cache/refrescar.
     */
    public static final String CATEGORIAS_LICENCIA = "categoriasLicencia";

    private CacheNames() {
        throw new UnsupportedOperationException("Clase de constantes");
    }
}
