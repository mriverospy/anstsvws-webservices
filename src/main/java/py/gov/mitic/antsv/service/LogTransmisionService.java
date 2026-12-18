package py.gov.mitic.antsv.service;

import org.springframework.data.domain.Page;
import py.gov.mitic.antsv.dto.LogTransmisionFiltroDTO;
import py.gov.mitic.antsv.dto.LogTransmisionResponseDTO;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;

/** Auditoria de transmisiones (RF.OT7.6). */
public interface LogTransmisionService {

    /**
     * Persiste el intento en su propia transaccion, para que el registro sobreviva
     * al rollback de la transmision rechazada.
     */
    void registrar(LogTransmisionPsicofisica log);

    Page<LogTransmisionResponseDTO> listar(LogTransmisionFiltroDTO filtro);
}
