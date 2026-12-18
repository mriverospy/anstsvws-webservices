package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.cache.CacheNames;
import py.gov.mitic.antsv.dto.DummyFiltroDTO;
import py.gov.mitic.antsv.dto.DummyRequestDTO;
import py.gov.mitic.antsv.dto.DummyResponseDTO;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.exceptions.RecursoDuplicadoException;
import py.gov.mitic.antsv.exceptions.RecursoNoEncontradoException;
import py.gov.mitic.antsv.mapper.DummyMapper;
import py.gov.mitic.antsv.model.Dummy;
import py.gov.mitic.antsv.repository.DummyRepository;
import py.gov.mitic.antsv.service.DummyService;
import py.gov.mitic.antsv.specification.DummySpecification;
import py.gov.mitic.antsv.util.PaginacionUtil;

/**
 * PLANTILLA DE IMPLEMENTACION DE SERVICE.
 * Aca viven las reglas de negocio y el control transaccional.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DummyServiceImpl implements DummyService {

    private static final String RECURSO = "Dummy";

    private final DummyRepository dummyRepository;
    private final DummyMapper dummyMapper;

    @Override
    public Page<DummyResponseDTO> listar(DummyFiltroDTO filtro) {
        Pageable pageable = PaginacionUtil.construir(
                filtro.getPagina(), filtro.getTamanio(), filtro.getOrdenarPor(), filtro.getDireccion());

        return dummyRepository
                .findAll(DummySpecification.conFiltro(filtro), pageable)
                .map(dummyMapper::aDto);
    }

    @Override
    @Cacheable(value = CacheNames.DUMMY, key = "#id")
    public DummyResponseDTO obtenerPorId(Long id) {
        return dummyMapper.aDto(buscarEntidad(id));
    }

    @Override
    public DummyResponseDTO obtenerPorCodigo(String codigo) {
        return dummyRepository.findByCodigo(codigo)
                .map(dummyMapper::aDto)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, codigo));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheNames.DUMMY, allEntries = true)
    public DummyResponseDTO crear(DummyRequestDTO request) {
        if (dummyRepository.existsByCodigo(request.getCodigo())) {
            throw new RecursoDuplicadoException(RECURSO, "codigo", request.getCodigo());
        }

        Dummy entidad = dummyMapper.aEntidad(request);
        entidad = dummyRepository.save(entidad);

        log.info("Dummy creado id={} codigo={}", entidad.getId(), entidad.getCodigo());
        return dummyMapper.aDto(entidad);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheNames.DUMMY, key = "#id")
    public DummyResponseDTO actualizar(Long id, DummyRequestDTO request) {
        Dummy entidad = buscarEntidad(id);

        if (EstadoEnum.ANULADO.equals(entidad.getEstado())) {
            throw new NegocioException("No es posible modificar un registro anulado");
        }
        if (dummyRepository.existsByCodigoAndIdNot(request.getCodigo(), id)) {
            throw new RecursoDuplicadoException(RECURSO, "codigo", request.getCodigo());
        }

        dummyMapper.actualizar(request, entidad);
        entidad = dummyRepository.save(entidad);

        log.info("Dummy actualizado id={}", id);
        return dummyMapper.aDto(entidad);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheNames.DUMMY, key = "#id")
    public void anular(Long id) {
        Dummy entidad = buscarEntidad(id);
        if (EstadoEnum.ANULADO.equals(entidad.getEstado())) {
            throw new NegocioException("El registro ya se encuentra anulado");
        }
        entidad.setEstado(EstadoEnum.ANULADO);
        dummyRepository.save(entidad);
        log.info("Dummy anulado id={}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheNames.DUMMY, key = "#id")
    public void eliminar(Long id) {
        Dummy entidad = buscarEntidad(id);
        dummyRepository.delete(entidad);
        log.warn("Dummy eliminado fisicamente id={}", id);
    }

    // ------------------------------------------------------------------
    private Dummy buscarEntidad(Long id) {
        return dummyRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    }
}
