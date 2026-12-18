package py.gov.mitic.antsv.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import py.gov.mitic.antsv.config.PsicofisicoProperties;
import py.gov.mitic.antsv.dto.AdjuntoDisponibleDTO;
import py.gov.mitic.antsv.dto.ArchivoAdjuntoDTO;
import py.gov.mitic.antsv.dto.ArchivoDescargaDTO;
import py.gov.mitic.antsv.dto.ConfirmacionRecepcionDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoFiltroDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;
import py.gov.mitic.antsv.exceptions.AntsvException;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.exceptions.RecursoDuplicadoException;
import py.gov.mitic.antsv.exceptions.RecursoNoEncontradoException;
import py.gov.mitic.antsv.mapper.ResultadoPsicofisicoMapper;
import py.gov.mitic.antsv.model.DocumentoResultadoPsicofisico;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;
import py.gov.mitic.antsv.model.Usuario;
import py.gov.mitic.antsv.repository.DocumentoResultadoPsicofisicoRepository;
import py.gov.mitic.antsv.repository.ResultadoAptitudPsicofisicaRepository;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.security.AlcanceEpsm;
import py.gov.mitic.antsv.security.UsuarioActual;
import py.gov.mitic.antsv.service.CategoriaLicenciaValidacionService;
import py.gov.mitic.antsv.service.FirmaPdfValidacionService;
import py.gov.mitic.antsv.service.FirmaPdfValidacionService.FirmaPdfInfo;
import py.gov.mitic.antsv.service.LogTransmisionService;
import py.gov.mitic.antsv.service.NombreUbicacionService;
import py.gov.mitic.antsv.service.NombreUbicacionService.NombresUbicacion;
import py.gov.mitic.antsv.service.ResultadoPsicofisicoService;
import py.gov.mitic.antsv.service.UbicacionValidacionService;
import py.gov.mitic.antsv.specification.ResultadoPsicofisicoSpecification;
import py.gov.mitic.antsv.util.FechaUtil;
import py.gov.mitic.antsv.util.HashUtil;
import py.gov.mitic.antsv.util.HttpUtil;
import py.gov.mitic.antsv.util.PaginacionUtil;
import py.gov.mitic.antsv.util.TextoUtil;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Recepcion de resultados psicofisicos.
 *
 * <p>El metodo {@link #recibir} concentra la secuencia completa: autorizacion de la
 * EPSM, idempotencia, coherencia del contenido, validez de los codigos geograficos,
 * adjuntos, persistencia y auditoria. Todo lo que decide el servidor (estado, fecha
 * de recepcion, IP, huellas) se calcula aca y nunca se toma del payload.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResultadoPsicofisicoServiceImpl implements ResultadoPsicofisicoService {

    private static final String RECURSO = "Resultado de aptitud psicofisica";

    private static final String MENSAJE_ERROR_INTERNO = "Error interno al procesar la transmision";

    /** Todo PDF valido arranca con esta firma. */
    private static final byte[] FIRMA_PDF = {0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

    private final ResultadoAptitudPsicofisicaRepository resultadoRepository;
    private final DocumentoResultadoPsicofisicoRepository documentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ResultadoPsicofisicoMapper mapper;
    private final LogTransmisionService logTransmisionService;
    private final PsicofisicoProperties propiedades;
    /** Acota las consultas a la EPSM del usuario, si la tiene. */
    private final AlcanceEpsm alcanceEpsm;
    /** Verifica los codigos de departamento y distrito contra el catalogo. */
    private final UbicacionValidacionService ubicacionValidacionService;
    /** Traduce los codigos de departamento y distrito a su nombre para las consultas. */
    private final NombreUbicacionService nombreUbicacionService;
    /** Verifica el codigo de categoria de licencia contra la tabla categoria_licencia. */
    private final CategoriaLicenciaValidacionService categoriaLicenciaValidacionService;
    private final py.gov.mitic.antsv.service.NacionalidadValidacionService nacionalidadValidacionService;
    /** Verifica la firma embebida en el PDF: presencia, integridad y cadena de confianza. */
    private final FirmaPdfValidacionService firmaPdfValidacionService;

    // ==================================================================
    // RF.OT7.1 / RF.OT7.2 / RF.OT7.5
    // ==================================================================

    @Override
    @Transactional
    public ConfirmacionRecepcionDTO recibir(ResultadoPsicofisicoRequestDTO request,
                                            HttpServletRequest peticion) {

        long inicio = System.nanoTime();
        String ip = HttpUtil.ipCliente(peticion);
        String usuario = UsuarioActual.username().orElse(null);

        // RF.OT7.6: un unico registro por request, que se graba cuando la transaccion
        // termina (commit o rollback). Asi el log nunca espera locks de esta transaccion
        // y refleja el resultado real, no el que se creia antes del commit.
        Intento intento = new Intento(request, usuario, ip, inicio);
        boolean programado = programarRegistro(intento);

        try {
            validarEpsmAutorizada(request, usuario);
            validarNoDuplicado(request);
            validarCoherencia(request);
            // Despues de la autorizacion a proposito: el catalogo geografico no tiene
            // por que responderle nada a una EPSM que no esta habilitada a transmitir.
            // Y antes de tocar los adjuntos, para no decodificar un PDF de varios megas
            // por una transmision que igual se va a rechazar.
            ubicacionValidacionService.validar(request);
            // Mismo criterio de orden. Se guarda el codigo canonico que devuelve el
            // validador (" par " -> "PAR"), no el texto tal como llego.
            request.setCodigoCategoriaLicencia(
                    categoriaLicenciaValidacionService.validar(request.getCodigoCategoriaLicencia()));

            request.setEvaluadoNacionalidad(
                    nacionalidadValidacionService.validar(request.getEvaluadoNacionalidad()));

            ResultadoAptitudPsicofisica entidad = mapper.aEntidad(request);
            entidad.setFechaHoraRecepcion(FechaUtil.ahora());
            entidad.setIpOrigen(ip);
            entidad.setEstado(EstadoEnum.ACTIVO);
            entidad.setEstadoProcesamiento(EstadoProcesamientoEnum.VALIDADO);

            DocumentoResultadoPsicofisico pdf = construirAdjunto(
                    request.getPdfResultado(), TipoAdjuntoPsicofisicoEnum.PDF_RESULTADO);
            entidad.agregarDocumento(pdf);

            agregarSiViene(entidad, request.getFotografiaEvaluado(),
                    TipoAdjuntoPsicofisicoEnum.FOTOGRAFIA_EVALUADO);
            agregarSiViene(entidad, request.getFirmaEvaluado(),
                    TipoAdjuntoPsicofisicoEnum.FIRMA_EVALUADO);
            agregarSiViene(entidad, request.getFirmaEvaluador(),
                    TipoAdjuntoPsicofisicoEnum.FIRMA_EVALUADOR);

            entidad.setHashPayload(calcularHuella(request, pdf.getHashSha256()));

            ResultadoAptitudPsicofisica guardado = resultadoRepository.save(entidad);

            intento.aceptado(guardado.getId(), guardado.getHashPayload(), pdf.getTamanioBytes());

            return ConfirmacionRecepcionDTO.builder()
                    .idRegistro(guardado.getId())
                    .codigoExamen(guardado.getCodigoExamen())
                    .fechaHoraRecepcion(guardado.getFechaHoraRecepcion())
                    .estadoProcesamiento(guardado.getEstadoProcesamiento())
                    .estadoDescripcion(guardado.getEstadoProcesamiento().getDescripcion())
                    .hashDocumento(pdf.getHashSha256())
                    .build();

        } catch (AccessDeniedException ex) {
            intento.fallido(HttpStatus.FORBIDDEN.value(),
                    CodigoErrorEnum.SIN_PERMISO.getCodigo(), ex.getMessage());
            throw ex;
        } catch (AntsvException ex) {
            intento.fallido(estadoHttpDe(ex), ex.getCodigoError().getCodigo(), ex.getMessage());
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Fallo inesperado al recibir la transmision de la EPSM {}",
                    request.getCodigoEpsm(), ex);
            intento.fallido(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    CodigoErrorEnum.INTERNO.getCodigo(), MENSAJE_ERROR_INTERNO);
            throw ex;
        } finally {
            if (!programado) {
                // Sin transaccion activa (p. ej. un test unitario): se graba en el momento.
                grabarIntento(intento, true);
            }
        }
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------

    /**
     * RF.OT7.4: no alcanza con estar autenticado. El codigo de EPSM del payload tiene
     * que ser el de la EPSM del usuario, para que una empresa habilitada no pueda
     * transmitir en nombre de otra.
     */
    private void validarEpsmAutorizada(ResultadoPsicofisicoRequestDTO request, String usuario) {
        if (!propiedades.validarEpsmDelToken()) {
            return;
        }

        String epsmDelUsuario = Optional.ofNullable(usuario)
                .flatMap(usuarioRepository::findByUsername)
                .map(Usuario::getCodigoEpsm)
                .orElse(null);

        if (TextoUtil.estaVacio(epsmDelUsuario)) {
            throw new AccessDeniedException(
                    "El usuario autenticado no tiene una EPSM asociada y no puede transmitir resultados");
        }
        if (!epsmDelUsuario.equalsIgnoreCase(request.getCodigoEpsm())) {
            log.warn("La EPSM {} intento transmitir en nombre de {}", epsmDelUsuario, request.getCodigoEpsm());
            throw new AccessDeniedException(
                    "El codigo de EPSM del registro no corresponde a la EPSM autenticada");
        }
    }

    /** Un reintento por corte de red no puede duplicar el examen. */
    private void validarNoDuplicado(ResultadoPsicofisicoRequestDTO request) {
        if (resultadoRepository.existsByCodigoEquipoRnmeAndCodigoExamen(
                request.getCodigoEquipoRnme(), request.getCodigoExamen())) {
            throw new RecursoDuplicadoException(
                    String.format("El examen %s del equipo %s ya fue recibido",
                            request.getCodigoExamen(), request.getCodigoEquipoRnme()));
        }
    }

    private void validarCoherencia(ResultadoPsicofisicoRequestDTO request) {
        LocalDateTime ahora = FechaUtil.ahora();
        LocalDateTime examen = request.getFechaHoraExamen();

        // Reloj del equipo adelantado
        if (examen.isAfter(ahora.plusMinutes(propiedades.toleranciaRelojMinutos()))) {
            throw new NegocioException("La fecha y hora del examen esta en el futuro");
        }

        // RF.OT7.1 pide transmision inmediata: se acota el atraso aceptable
        long horasAtraso = Duration.between(examen, ahora).toHours();
        if (horasAtraso > propiedades.toleranciaTransmisionHoras()) {
            throw new NegocioException(String.format(
                    "La transmision supera el plazo permitido: el examen es de hace %d horas y el maximo es %d",
                    horasAtraso, propiedades.toleranciaTransmisionHoras()));
        }

        if (request.getResultadoFinal().requiereRestricciones()
                && TextoUtil.estaVacio(request.getRestricciones())) {
            throw new NegocioException(
                    "Debe detallar las restricciones cuando el resultado es APTO_CON_RESTRICCIONES");
        }

        if (request.getEvaluadoFechaNacimiento() != null
                && !request.getEvaluadoFechaNacimiento().isBefore(examen.toLocalDate())) {
            throw new NegocioException("La fecha de nacimiento del evaluado debe ser anterior al examen");
        }
    }

    // ------------------------------------------------------------------
    // Adjuntos
    // ------------------------------------------------------------------

    private void agregarSiViene(ResultadoAptitudPsicofisica entidad,
                                ArchivoAdjuntoDTO adjunto,
                                TipoAdjuntoPsicofisicoEnum tipo) {
        if (adjunto != null) {
            entidad.agregarDocumento(construirAdjunto(adjunto, tipo));
        }
    }

    private DocumentoResultadoPsicofisico construirAdjunto(ArchivoAdjuntoDTO dto,
                                                           TipoAdjuntoPsicofisicoEnum tipo) {
        byte[] contenido = decodificar(dto, tipo);
        long maximo = tipo == TipoAdjuntoPsicofisicoEnum.PDF_RESULTADO
                ? propiedades.tamanioMaximoPdfBytes()
                : propiedades.tamanioMaximoImagenBytes();

        if (contenido.length == 0) {
            throw new NegocioException("El archivo " + tipo + " llego vacio");
        }
        if (contenido.length > maximo) {
            throw new NegocioException(String.format(
                    "El archivo %s pesa %d bytes y el maximo permitido es %d",
                    tipo, contenido.length, maximo));
        }

        String hashCalculado = HashUtil.sha256Hex(contenido);
        if (!TextoUtil.estaVacio(dto.getHashSha256())
                && !HashUtil.coincide(dto.getHashSha256(), hashCalculado)) {
            throw new NegocioException("El hash declarado del archivo " + tipo
                    + " no coincide con el contenido recibido");
        }

        boolean firmado = false;
        if (tipo == TipoAdjuntoPsicofisicoEnum.PDF_RESULTADO) {
            validarEsPdf(contenido);
            // Hasta donde se verifica lo decide antsv.firma-digital.nivel. Una firma
            // presente pero invalida lanza NegocioException aunque la firma no se exija.
            // Corre antes del save(): un rechazo aca no deja nada grabado.
            FirmaPdfInfo firma = firmaPdfValidacionService.verificar(contenido);
            firmado = firma.firmado();
            if (!firmado) {
                throw new NegocioException(
                        "El PDF del resultado no tiene una firma electronica embebida");
            }
        }

        return DocumentoResultadoPsicofisico.builder()
                .tipo(tipo)
                .nombreArchivo(dto.getNombreArchivo())
                .tipoMime(dto.getTipoMime())
                .tamanioBytes((long) contenido.length)
                .hashSha256(hashCalculado)
                .firmadoElectronicamente(firmado)
                .contenido(contenido)
                .build();
    }

    /** Tolera el prefijo {@code data:application/pdf;base64,} que agregan algunos clientes. */
    private byte[] decodificar(ArchivoAdjuntoDTO dto, TipoAdjuntoPsicofisicoEnum tipo) {
        String base64 = dto.getContenidoBase64().trim();
        int coma = base64.indexOf(',');
        if (base64.startsWith("data:") && coma > 0) {
            base64 = base64.substring(coma + 1);
        }
        try {
            return Base64.getDecoder().decode(base64.replaceAll("\\s", ""));
        } catch (IllegalArgumentException ex) {
            throw new NegocioException("El contenido del archivo " + tipo + " no es Base64 valido", ex);
        }
    }

    private void validarEsPdf(byte[] contenido) {
        if (contenido.length < FIRMA_PDF.length) {
            throw new NegocioException("El archivo enviado como PDF no tiene formato PDF");
        }
        for (int i = 0; i < FIRMA_PDF.length; i++) {
            if (contenido[i] != FIRMA_PDF[i]) {
                throw new NegocioException("El archivo enviado como PDF no tiene formato PDF");
            }
        }
    }

    /**
     * Huella del registro: identifica la transmision sin tener que volver a serializar
     * el payload completo, que con un PDF de varios megas duplicaria la memoria usada.
     */
    private String calcularHuella(ResultadoPsicofisicoRequestDTO request, String hashPdf) {
        String semilla = String.join("|",
                request.getCodigoEpsm(),
                request.getCodigoEquipoRnme(),
                request.getCodigoExamen(),
                String.valueOf(request.getFechaHoraExamen()),
                request.getEvaluadoNroDocumento(),
                String.valueOf(request.getResultadoFinal()),
                hashPdf);
        return HashUtil.sha256Hex(semilla);
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<ResultadoPsicofisicoResponseDTO> listar(ResultadoPsicofisicoFiltroDTO filtro) {
        // Un usuario de EPSM solo ve lo suyo, aunque pida otro codigo en el filtro.
        filtro.setCodigoEpsm(alcanceEpsm.codigoParaFiltro(filtro.getCodigoEpsm()));

        Pageable pageable = PaginacionUtil.construir(
                filtro.getPagina(), filtro.getTamanio(),
                filtro.getOrdenarPor() == null ? "fechaHoraExamen" : filtro.getOrdenarPor(),
                filtro.getDireccion());

        Page<ResultadoPsicofisicoResponseDTO> pagina = resultadoRepository
                .findAll(ResultadoPsicofisicoSpecification.conFiltro(filtro), pageable)
                .map(mapper::aDto);

        completarVista(pagina.getContent());
        return pagina;
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoPsicofisicoResponseDTO obtenerPorId(Long id) {
        ResultadoAptitudPsicofisica entidad = buscarEntidad(id);
        alcanceEpsm.verificar(entidad.getCodigoEpsm(), RECURSO, id);

        ResultadoPsicofisicoResponseDTO dto = mapper.aDto(entidad);
        completarVista(List.of(dto));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoPsicofisicoResponseDTO obtenerPorExamen(String codigoEquipoRnme, String codigoExamen) {
        ResultadoPsicofisicoResponseDTO dto = resultadoRepository
                .findByCodigoEquipoRnmeAndCodigoExamen(codigoEquipoRnme, codigoExamen)
                .map(mapper::aDto)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, codigoExamen));

        alcanceEpsm.verificar(dto.getCodigoEpsm(), RECURSO, codigoExamen);

        completarVista(List.of(dto));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivoDescargaDTO descargarAdjunto(Long id, TipoAdjuntoPsicofisicoEnum tipo) {
        // Primero el alcance: un id de otra EPSM responde 404 igual que uno inexistente,
        // sin revelar si tiene o no ese adjunto.
        alcanceEpsm.verificar(buscarEntidad(id).getCodigoEpsm(), RECURSO, id);

        DocumentoResultadoPsicofisico documento = documentoRepository
                .findByResultadoIdAndTipo(id, tipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Adjunto " + tipo + " del resultado", id));

        return new ArchivoDescargaDTO(
                documento.getNombreArchivo(),
                documento.getTipoMime(),
                documento.getHashSha256(),
                documento.getContenido());
    }

    @Override
    @Transactional
    public ResultadoPsicofisicoResponseDTO cambiarEstadoProcesamiento(
            Long id, EstadoProcesamientoEnum nuevoEstado, String motivo) {

        ResultadoAptitudPsicofisica entidad = buscarEntidad(id);

        if (nuevoEstado == EstadoProcesamientoEnum.RECHAZADO && TextoUtil.estaVacio(motivo)) {
            throw new NegocioException("Debe indicar el motivo del rechazo");
        }

        entidad.setEstadoProcesamiento(nuevoEstado);
        entidad.setMotivoRechazo(
                nuevoEstado == EstadoProcesamientoEnum.RECHAZADO ? motivo : null);

        log.info("Resultado psicofisico id={} paso a estado {}", id, nuevoEstado);

        ResultadoPsicofisicoResponseDTO dto = mapper.aDto(resultadoRepository.save(entidad));
        completarVista(List.of(dto));
        return dto;
    }

    /** Todo lo que el mapper no puede sacar de la entidad: adjuntos y nombres de ubicacion. */
    private void completarVista(List<ResultadoPsicofisicoResponseDTO> destinos) {
        completarAdjuntos(destinos);
        completarNombresUbicacion(destinos);
    }

    /**
     * Agrega el nombre de departamento y distrito, del evaluado y del equipo, a partir
     * del catalogo cacheado: no hay consulta a la base por registro.
     *
     * <p>Si un codigo no esta en el catalogo el nombre queda {@code null} (y se omite
     * del JSON); la pantalla muestra el codigo en ese caso. Un fallo al leer el
     * catalogo no debe tumbar la consulta, por eso se captura y se registra.</p>
     */
    private void completarNombresUbicacion(List<ResultadoPsicofisicoResponseDTO> destinos) {
        if (destinos.isEmpty()) {
            return;
        }
        NombresUbicacion nombres;
        try {
            nombres = nombreUbicacionService.nombresVigentes();
        } catch (RuntimeException ex) {
            log.error("No se pudo leer el catalogo de ubicaciones; se devuelven solo los codigos", ex);
            return;
        }
        if (nombres == null) {
            return;
        }
        destinos.forEach(dto -> {
            dto.setNombreDepartamento(nombres.departamento(dto.getCodigoDepartamento()));
            dto.setNombreDistrito(nombres.distrito(dto.getCodigoDepartamento(), dto.getCodigoDistrito()));
            dto.setNombreDepartamentoEquipo(nombres.departamento(dto.getCodigoDepartamentoEquipo()));
            dto.setNombreDistritoEquipo(
                    nombres.distrito(dto.getCodigoDepartamentoEquipo(), dto.getCodigoDistritoEquipo()));
        });
    }

    /**
     * Completa la lista de adjuntos de los DTO ya mapeados con una unica consulta de
     * metadatos, en lugar de una por registro.
     */
    private void completarAdjuntos(List<ResultadoPsicofisicoResponseDTO> destinos) {
        if (destinos.isEmpty()) {
            return;
        }

        Collection<Long> ids = destinos.stream()
                .map(ResultadoPsicofisicoResponseDTO::getId)
                .toList();

        Map<Long, List<AdjuntoDisponibleDTO>> porResultado = documentoRepository.buscarMetadatos(ids)
                .stream()
                .collect(Collectors.groupingBy(AdjuntoDisponibleDTO::getResultadoId));

        destinos.forEach(dto -> dto.setAdjuntos(
                porResultado.getOrDefault(dto.getId(), List.of())));
    }

    private ResultadoAptitudPsicofisica buscarEntidad(Long id) {
        return resultadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    }

    // ------------------------------------------------------------------
    // RF.OT7.6
    // ------------------------------------------------------------------

    /**
     * Agenda la grabacion del intento para cuando termine la transaccion de {@link #recibir}.
     *
     * <p>No se puede grabar antes: el log referencia {@code resultado_id} con FK y, mientras
     * la transaccion principal no confirme, la fila del resultado esta bloqueada. Un insert
     * en otra transaccion ({@code REQUIRES_NEW}) quedaba esperando ese lock hasta el
     * {@code Lock wait timeout}.</p>
     *
     * @return {@code false} si no hay transaccion activa y hay que grabar en el momento
     */
    private boolean programarRegistro(Intento intento) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                // Se ejecuta tanto con commit como con rollback. registrar() abre su propia
                // transaccion (REQUIRES_NEW), requisito de Spring para acceder a datos aca.
                grabarIntento(intento, status == STATUS_COMMITTED);
            }
        });
        return true;
    }

    private void grabarIntento(Intento intento, boolean confirmada) {
        if (intento.exito && !confirmada) {
            // Todo salio bien en recibir(), pero el commit fallo: el resultado no existe.
            intento.fallido(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    CodigoErrorEnum.INTERNO.getCodigo(), "La transaccion no pudo confirmarse");
        }

        ResultadoPsicofisicoRequestDTO request = intento.request;

        if (intento.exito) {
            log.info("Resultado psicofisico recibido id={} epsm={} equipo={} examen={}",
                    intento.resultadoId, request.getCodigoEpsm(),
                    request.getCodigoEquipoRnme(), request.getCodigoExamen());
        }

        // registrar() nunca lanza excepciones: si la auditoria falla, queda en el log de app.
        logTransmisionService.registrar(LogTransmisionPsicofisica.builder()
                .fechaHora(intento.fechaHora)
                .codigoEpsm(request.getCodigoEpsm())
                .codigoEquipoRnme(request.getCodigoEquipoRnme())
                .codigoExamen(request.getCodigoExamen())
                .usuario(intento.usuario)
                .ipOrigen(intento.ip)
                .exito(intento.exito)
                .estadoHttp(intento.estadoHttp)
                .codigoError(intento.codigoError)
                .mensaje(TextoUtil.estaVacio(intento.mensaje) ? null
                        : intento.mensaje.substring(0, Math.min(intento.mensaje.length(), 1000)))
                .resultadoId(intento.resultadoId)
                .hashPayload(intento.hashPayload)
                .tamanioPayloadBytes(intento.tamanio)
                .duracionMs((int) ((System.nanoTime() - intento.inicio) / 1_000_000))
                .build());
    }

    /**
     * Estado del intento de transmision. Arranca como error interno, de modo que cualquier
     * salida no prevista quede registrada como fallo.
     */
    private static final class Intento {
        private final ResultadoPsicofisicoRequestDTO request;
        private final String usuario;
        private final String ip;
        private final long inicio;
        private final LocalDateTime fechaHora = FechaUtil.ahora();

        private boolean exito = false;
        private int estadoHttp = HttpStatus.INTERNAL_SERVER_ERROR.value();
        private String codigoError = CodigoErrorEnum.INTERNO.getCodigo();
        private String mensaje = MENSAJE_ERROR_INTERNO;
        private Long resultadoId;
        private String hashPayload;
        private Long tamanio;

        private Intento(ResultadoPsicofisicoRequestDTO request, String usuario, String ip, long inicio) {
            this.request = request;
            this.usuario = usuario;
            this.ip = ip;
            this.inicio = inicio;
        }

        private void aceptado(Long resultadoId, String hashPayload, Long tamanio) {
            this.exito = true;
            this.estadoHttp = HttpStatus.CREATED.value();
            this.codigoError = null;
            this.mensaje = "Transmision aceptada";
            this.resultadoId = resultadoId;
            this.hashPayload = hashPayload;
            this.tamanio = tamanio;
        }

        private void fallido(int estadoHttp, String codigoError, String mensaje) {
            this.exito = false;
            this.estadoHttp = estadoHttp;
            this.codigoError = codigoError;
            this.mensaje = mensaje;
            // Tras un rollback el resultado no existe: no se puede referenciar.
            this.resultadoId = null;
            this.hashPayload = null;
            this.tamanio = null;
        }
    }

    /** Mismo mapeo que aplica {@code ManejadorGlobalExcepciones}, para que el log coincida. */
    private int estadoHttpDe(AntsvException ex) {
        return switch (ex.getCodigoError()) {
            case VALIDACION -> HttpStatus.BAD_REQUEST.value();
            case NO_AUTENTICADO -> HttpStatus.UNAUTHORIZED.value();
            case SIN_PERMISO -> HttpStatus.FORBIDDEN.value();
            case NO_ENCONTRADO -> HttpStatus.NOT_FOUND.value();
            case CONFLICTO -> HttpStatus.CONFLICT.value();
            case REGLA_NEGOCIO -> HttpStatus.UNPROCESSABLE_ENTITY.value();
            case INTEGRACION -> HttpStatus.BAD_GATEWAY.value();
            default -> HttpStatus.INTERNAL_SERVER_ERROR.value();
        };
    }
}
