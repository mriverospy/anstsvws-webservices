package py.gov.mitic.antsv.service;

import org.springframework.data.domain.Page;
import py.gov.mitic.antsv.dto.DummyFiltroDTO;
import py.gov.mitic.antsv.dto.DummyRequestDTO;
import py.gov.mitic.antsv.dto.DummyResponseDTO;

/**
 * PLANTILLA DE SERVICE (contrato).
 * La interfaz declara el caso de uso; la implementacion vive en {@code service.impl}.
 */
public interface DummyService {

    Page<DummyResponseDTO> listar(DummyFiltroDTO filtro);

    DummyResponseDTO obtenerPorId(Long id);

    DummyResponseDTO obtenerPorCodigo(String codigo);

    DummyResponseDTO crear(DummyRequestDTO request);

    DummyResponseDTO actualizar(Long id, DummyRequestDTO request);

    void anular(Long id);

    void eliminar(Long id);
}
