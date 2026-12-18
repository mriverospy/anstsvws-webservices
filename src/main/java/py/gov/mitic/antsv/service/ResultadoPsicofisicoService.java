package py.gov.mitic.antsv.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import py.gov.mitic.antsv.dto.ArchivoDescargaDTO;
import py.gov.mitic.antsv.dto.ConfirmacionRecepcionDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoFiltroDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;

/** Recepcion y consulta de resultados de aptitud psicofisica (RF.OT7). */
public interface ResultadoPsicofisicoService {

    /**
     * Valida y persiste una transmision de la EPSM (RF.OT7.1, RF.OT7.2, RF.OT7.5).
     * Deja registro del intento en el log de auditoria, resulte exitoso o no (RF.OT7.6).
     */
    ConfirmacionRecepcionDTO recibir(ResultadoPsicofisicoRequestDTO request, HttpServletRequest peticion);

    Page<ResultadoPsicofisicoResponseDTO> listar(ResultadoPsicofisicoFiltroDTO filtro);

    ResultadoPsicofisicoResponseDTO obtenerPorId(Long id);

    ResultadoPsicofisicoResponseDTO obtenerPorExamen(String codigoEquipoRnme, String codigoExamen);

    ArchivoDescargaDTO descargarAdjunto(Long id, TipoAdjuntoPsicofisicoEnum tipo);

    ResultadoPsicofisicoResponseDTO cambiarEstadoProcesamiento(Long id,
                                                               EstadoProcesamientoEnum nuevoEstado,
                                                               String motivo);
}
