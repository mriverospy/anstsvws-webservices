package py.gov.mitic.antsv.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

/**
 * Operaciones manuales sobre el cache (limpieza desde endpoints de administracion,
 * invalidacion cruzada entre servicios, etc.).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final CacheManager cacheManager;

    public Collection<String> listarCaches() {
        return cacheManager.getCacheNames();
    }

    public void limpiar(String nombreCache) {
        Optional.ofNullable(cacheManager.getCache(nombreCache))
                .ifPresent(cache -> {
                    cache.clear();
                    log.info("Cache '{}' limpiado", nombreCache);
                });
    }

    public void limpiarTodo() {
        cacheManager.getCacheNames().forEach(this::limpiar);
    }

    public void evictar(String nombreCache, Object clave) {
        Cache cache = cacheManager.getCache(nombreCache);
        if (cache != null) {
            cache.evictIfPresent(clave);
        }
    }
}
