package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.cache.CacheNames;
import py.gov.mitic.antsv.repository.CiudadRepository;
import py.gov.mitic.antsv.repository.DepartamentoRepository;
import py.gov.mitic.antsv.service.NombreUbicacionService;
import py.gov.mitic.antsv.util.CodigoUbicacionUtil;
import py.gov.mitic.antsv.util.TextoUtil;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NombreUbicacionServiceImpl implements NombreUbicacionService {

    private final DepartamentoRepository departamentoRepository;
    private final CiudadRepository ciudadRepository;

    /**
     * Comparte el cache {@code UBICACIONES} con el catalogo: cuando se invalida entero
     * (recarga del catalogo), los nombres se recalculan junto con los codigos.
     */
    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'nombres'")
    public NombresUbicacion nombresVigentes() {
        Map<String, String> departamentos = new HashMap<>();
        for (Object[] fila : departamentoRepository.listarNombres()) {
            String codigo = (String) fila[0];
            if (!TextoUtil.estaVacio(codigo)) {
                departamentos.put(CodigoUbicacionUtil.normalizar(codigo), (String) fila[1]);
            }
        }

        Map<String, Map<String, String>> distritos = new HashMap<>();
        for (Object[] fila : ciudadRepository.listarNombres()) {
            String depto = (String) fila[0];
            String distrito = (String) fila[1];
            if (TextoUtil.estaVacio(depto) || TextoUtil.estaVacio(distrito)) {
                continue;
            }
            distritos.computeIfAbsent(CodigoUbicacionUtil.normalizar(depto), k -> new HashMap<>())
                    .put(CodigoUbicacionUtil.normalizar(distrito), (String) fila[2]);
        }

        log.info("Nombres de ubicacion cargados: {} departamentos, {} distritos",
                departamentos.size(),
                distritos.values().stream().mapToInt(Map::size).sum());

        Map<String, Map<String, String>> distritosInmutables = new HashMap<>();
        distritos.forEach((depto, porCodigo) -> distritosInmutables.put(depto, Map.copyOf(porCodigo)));

        return new NombresUbicacion(Map.copyOf(departamentos), Map.copyOf(distritosInmutables));
    }
}
