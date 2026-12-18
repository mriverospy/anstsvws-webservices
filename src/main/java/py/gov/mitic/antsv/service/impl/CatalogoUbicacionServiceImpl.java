package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.cache.CacheNames;
import py.gov.mitic.antsv.dto.CiudadResponseDTO;
import py.gov.mitic.antsv.dto.DepartamentoResponseDTO;
import py.gov.mitic.antsv.dto.PaisResponseDTO;
import py.gov.mitic.antsv.dto.NacionalidadResponseDTO;
import py.gov.mitic.antsv.mapper.UbicacionMapper;
import py.gov.mitic.antsv.repository.CiudadRepository;
import py.gov.mitic.antsv.repository.DepartamentoRepository;
import py.gov.mitic.antsv.repository.PaisRepository;
import py.gov.mitic.antsv.repository.NacionalidadRepository;
import py.gov.mitic.antsv.service.CatalogoUbicacionService;
import py.gov.mitic.antsv.util.CodigoUbicacionUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogoUbicacionServiceImpl implements CatalogoUbicacionService {

    private final PaisRepository paisRepository;
    private final NacionalidadRepository nacionalidadRepository;
    private final DepartamentoRepository departamentoRepository;
    private final CiudadRepository ciudadRepository;
    private final UbicacionMapper ubicacionMapper;

    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'paises'")
    public List<PaisResponseDTO> listarPaises() {
        return ubicacionMapper.aDtoPaises(paisRepository.findAllByOrderByDescripcionAsc());
    }

    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'nacionalidades'")
    public List<NacionalidadResponseDTO> listarNacionalidades() {
        return ubicacionMapper.aDtoNacionalidades(nacionalidadRepository.findAllByActivoTrueOrderByDescripcionAsc());
    }

    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'departamentos:' + #idPais")
    public List<DepartamentoResponseDTO> listarDepartamentos(Integer idPais) {
        return ubicacionMapper.aDtoDepartamentos(
                idPais == null
                        ? departamentoRepository.findAllByOrderByDescripcionAsc()
                        : departamentoRepository.findByPaisIdPaisOrderByDescripcionAsc(idPais));
    }

    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'ciudades:' + #idDepartamento")
    public List<CiudadResponseDTO> listarCiudades(Integer idDepartamento) {
        return ubicacionMapper.aDtoCiudades(
                ciudadRepository.findByDepartamentoIdDepartamentoOrderByDescripcionAsc(idDepartamento));
    }

    /**
     * Arma la fotografia completa con dos consultas de proyeccion. El catalogo son
     * unas pocas miles de filas de texto corto: entra holgado en memoria y evita
     * pegarle a la base por cada registro de un lote.
     */
    @Override
    @Cacheable(value = CacheNames.UBICACIONES, key = "'codigos'")
    public CodigosUbicacion codigosVigentes() {
        Set<String> departamentos = new HashSet<>();
        Map<String, String> origenDepartamento = new HashMap<>();

        for (String crudo : departamentoRepository.listarCodigos()) {
            String normalizado = CodigoUbicacionUtil.normalizar(crudo);
            if (normalizado == null) {
                continue;
            }
            String previo = origenDepartamento.putIfAbsent(normalizado, crudo);
            if (previo != null && !previo.equals(crudo)) {
                // Dato sucio: dos filas distintas compiten por el mismo codigo logico
                log.warn("Codigos de departamento ambiguos: '{}' y '{}' normalizan a '{}'",
                        previo, crudo, normalizado);
            }
            departamentos.add(normalizado);
        }

        Map<String, Set<String>> distritosPorDepartamento = new HashMap<>();
        Set<String> distritos = new HashSet<>();

        for (CiudadRepository.ParUbicacion par : ciudadRepository.listarParesValidos()) {
            String departamento = CodigoUbicacionUtil.normalizar(par.getCodigoDepartamento());
            String distrito = CodigoUbicacionUtil.normalizar(par.getCodigoDistrito());
            if (departamento == null || distrito == null) {
                continue;
            }
            distritosPorDepartamento
                    .computeIfAbsent(departamento, k -> new HashSet<>())
                    .add(distrito);
            distritos.add(distrito);
        }

        distritosPorDepartamento.replaceAll((k, v) -> Collections.unmodifiableSet(v));

        log.info("Catalogo de ubicaciones cargado en cache: {} departamentos, {} distritos",
                departamentos.size(), distritos.size());

        return new CodigosUbicacion(
                Collections.unmodifiableSet(departamentos),
                Collections.unmodifiableMap(distritosPorDepartamento),
                Collections.unmodifiableSet(distritos));
    }

    @Override
    @CacheEvict(value = CacheNames.UBICACIONES, allEntries = true)
    public void refrescarCache() {
        log.info("Cache del catalogo de ubicaciones invalidado");
    }
}
