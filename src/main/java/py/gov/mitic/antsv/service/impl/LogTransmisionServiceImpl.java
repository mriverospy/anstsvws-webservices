package py.gov.mitic.antsv.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import py.gov.mitic.antsv.dto.LogTransmisionFiltroDTO;
import py.gov.mitic.antsv.dto.LogTransmisionResponseDTO;
import py.gov.mitic.antsv.mapper.LogTransmisionMapper;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;
import py.gov.mitic.antsv.repository.LogTransmisionPsicofisicaRepository;
import py.gov.mitic.antsv.security.AlcanceEpsm;
import py.gov.mitic.antsv.service.LogTransmisionService;
import py.gov.mitic.antsv.specification.LogTransmisionSpecification;
import py.gov.mitic.antsv.util.FechaUtil;
import py.gov.mitic.antsv.util.PaginacionUtil;

@Slf4j
@Service
public class LogTransmisionServiceImpl implements LogTransmisionService {

    private final LogTransmisionPsicofisicaRepository logRepository;
    private final LogTransmisionMapper logMapper;

    /** Acota el log a los intentos de las cuentas de la EPSM del usuario, si la tiene. */
    private final AlcanceEpsm alcanceEpsm;

    /** Transaccion propia (REQUIRES_NEW) para grabar el log. */
    private final TransactionTemplate transaccionNueva;

    public LogTransmisionServiceImpl(LogTransmisionPsicofisicaRepository logRepository,
                                     LogTransmisionMapper logMapper,
                                     AlcanceEpsm alcanceEpsm,
                                     PlatformTransactionManager transactionManager) {
        this.logRepository = logRepository;
        this.logMapper = logMapper;
        this.alcanceEpsm = alcanceEpsm;
        this.transaccionNueva = new TransactionTemplate(transactionManager);
        this.transaccionNueva.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Graba el log en una transaccion propia ({@code REQUIRES_NEW}): cuando la transmision
     * se rechaza, la transaccion principal hace rollback y el registro del intento fallido
     * no puede perderse con ella (RF.OT7.6).
     *
     * <p>El {@code try/catch} esta <b>afuera</b> de la transaccion a proposito. Si estuviera
     * adentro, la excepcion del repositorio marcaria la transaccion como rollback-only y el
     * commit terminaria en {@code UnexpectedRollbackException}, que si llega al llamador.
     * Asi, si la auditoria falla, la transaccion se revierte limpia y el metodo no lanza.</p>
     */
    @Override
    public void registrar(LogTransmisionPsicofisica entrada) {
        if (entrada.getFechaHora() == null) {
            entrada.setFechaHora(FechaUtil.ahora());
        }
        try {
            transaccionNueva.executeWithoutResult(estado -> logRepository.save(entrada));
        } catch (Exception ex) {
            // Que falle la auditoria no puede tumbar la transmision: se deja rastro en el log de app.
            log.error("No se pudo registrar el log de transmision de la EPSM {}", entrada.getCodigoEpsm(), ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LogTransmisionResponseDTO> listar(LogTransmisionFiltroDTO filtro) {
        Pageable pageable = PaginacionUtil.construir(
                filtro.getPagina(), filtro.getTamanio(),
                filtro.getOrdenarPor() == null ? "fechaHora" : filtro.getOrdenarPor(),
                filtro.getDireccion());

        // Funcionario ANTSV: sobreLogs() devuelve null y Spring Data lo ignora.
        // Usuario de EPSM: solo los intentos hechos con las cuentas de su empresa.
        return logRepository
                .findAll(LogTransmisionSpecification.conFiltro(filtro).and(alcanceEpsm.sobreLogs()), pageable)
                .map(logMapper::aDto);
    }
}
