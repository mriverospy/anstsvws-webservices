package py.gov.mitic.antsv.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import py.gov.mitic.antsv.cache.CacheNames;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                CacheNames.PARAMETROS,
                CacheNames.CATALOGOS,
                CacheNames.USUARIOS,
                CacheNames.DUMMY,
                // Sin registrar aca, @Cacheable sobre el catalogo geografico no
                // guarda nada y el validador consulta la base en cada recepcion.
                CacheNames.UBICACIONES,
                // Idem para el catalogo de categorias de licencia.
                CacheNames.CATEGORIAS_LICENCIA);

        manager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(50)
                .maximumSize(1_000)
                // El catalogo cambia poco: 30 minutos de atraso maximo es aceptable,
                // y POST /api/v1/ubicaciones/cache/refrescar lo baja a cero cuando
                // se recarga el catalogo y hace falta que se vea enseguida.
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .recordStats());

        return manager;
    }
}
