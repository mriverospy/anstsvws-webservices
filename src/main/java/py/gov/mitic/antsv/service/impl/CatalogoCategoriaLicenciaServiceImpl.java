package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.cache.CacheNames;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.mapper.CategoriaLicenciaMapper;
import py.gov.mitic.antsv.repository.CategoriaLicenciaRepository;
import py.gov.mitic.antsv.service.CatalogoCategoriaLicenciaService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogoCategoriaLicenciaServiceImpl implements CatalogoCategoriaLicenciaService {

    private final CategoriaLicenciaRepository repository;
    private final CategoriaLicenciaMapper mapper;

    @Override
    @Cacheable(value = CacheNames.CATEGORIAS_LICENCIA, key = "'vigentes'")
    public List<CategoriaLicenciaResponseDTO> listarVigentes() {
        // List.copyOf: lo que queda en el cache es inmutable, nadie lo altera por error.
        return List.copyOf(mapper.aDto(repository.findAllByActivoTrueOrderByCodigoAsc()));
    }

    @Override
    @CacheEvict(value = CacheNames.CATEGORIAS_LICENCIA, allEntries = true)
    public void refrescarCache() {
        log.info("Cache de categorias de licencia invalidado");
    }
}
