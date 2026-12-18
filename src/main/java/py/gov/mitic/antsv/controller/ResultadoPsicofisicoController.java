package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import py.gov.mitic.antsv.dto.ArchivoDescargaDTO;
import py.gov.mitic.antsv.dto.ConfirmacionRecepcionDTO;
import py.gov.mitic.antsv.dto.LogTransmisionFiltroDTO;
import py.gov.mitic.antsv.dto.LogTransmisionResponseDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoFiltroDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.dto.common.PageResponse;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;
import py.gov.mitic.antsv.service.LogTransmisionService;
import py.gov.mitic.antsv.service.ResultadoPsicofisicoService;

import java.net.URI;

/**
 * API de recepcion de resultados de aptitud psicofisica (RF.OT7).
 *
 * <p>Todos los endpoints exigen token JWT. La transmision ademas exige la autoridad
 * {@code psicofisico:transmitir}, que en la practica tienen solo las cuentas de las
 * EPSM habilitadas por la ANTSV (RF.OT7.4).</p>
 */
@RestController
@RequestMapping("/api/v1/resultados-psicofisicos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Resultados psicofisicos",
        description = "Recepcion y consulta de examenes de aptitud psicofisica de las EPSM")
public class ResultadoPsicofisicoController {

    private final ResultadoPsicofisicoService resultadoService;
    private final LogTransmisionService logTransmisionService;

    // ==================================================================
    // RF.OT7.1 / RF.OT7.5
    // ==================================================================

    @PostMapping
    @PreAuthorize("hasAuthority('psicofisico:transmitir')")
    @Operation(summary = "Transmitir el resultado de un examen",
            description = """
                    Recibe el registro completo del examen con el PDF firmado y devuelve el acuse
                    de recibo con el identificador asignado, el timestamp de recepcion y el estado.
                    Reenviar el mismo codigo de examen desde el mismo equipo devuelve 409.""")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "Transmision aceptada y almacenada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Payload incompleto o mal formado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403", description = "La EPSM del registro no es la del usuario autenticado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "El examen ya fue recibido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "422", description = "El contenido no cumple una regla de negocio")
    })
    public ResponseEntity<ApiResponse<ConfirmacionRecepcionDTO>> transmitir(
            @Valid @RequestBody ResultadoPsicofisicoRequestDTO request,
            HttpServletRequest peticion,
            UriComponentsBuilder uriBuilder) {

        ConfirmacionRecepcionDTO confirmacion = resultadoService.recibir(request, peticion);

        URI ubicacion = uriBuilder.path("/api/v1/resultados-psicofisicos/{id}")
                .buildAndExpand(confirmacion.getIdRegistro()).toUri();

        return ResponseEntity.created(ubicacion)
                .body(ApiResponse.ok(confirmacion, "Resultado recibido correctamente"));
    }

    // ==================================================================
    // Consultas de la ANTSV
    // ==================================================================

    @GetMapping
    @PreAuthorize("hasAuthority('psicofisico:ver')")
    @Operation(summary = "Listar resultados con filtros y paginacion")
    public ResponseEntity<ApiResponse<PageResponse<ResultadoPsicofisicoResponseDTO>>> listar(
            @Valid @ModelAttribute ResultadoPsicofisicoFiltroDTO filtro) {

        Page<ResultadoPsicofisicoResponseDTO> pagina = resultadoService.listar(filtro);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.de(pagina)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('psicofisico:ver')")
    @Operation(summary = "Obtener el detalle de un resultado")
    public ResponseEntity<ApiResponse<ResultadoPsicofisicoResponseDTO>> obtener(
            @Parameter(description = "Identificador del registro", example = "84213")
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(resultadoService.obtenerPorId(id)));
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAuthority('psicofisico:ver')")
    @Operation(summary = "Obtener un resultado por equipo y codigo de examen",
            description = "Pensado para resolver el codigo QR del reporte.")
    public ResponseEntity<ApiResponse<ResultadoPsicofisicoResponseDTO>> obtenerPorExamen(
            @RequestParam String codigoEquipoRnme,
            @RequestParam String codigoExamen) {

        return ResponseEntity.ok(
                ApiResponse.ok(resultadoService.obtenerPorExamen(codigoEquipoRnme, codigoExamen)));
    }

    @GetMapping("/{id}/documento")
    @PreAuthorize("hasAuthority('psicofisico:descargar')")
    @Operation(summary = "Descargar el PDF firmado del resultado",
            description = "Devuelve el archivo tal cual fue recibido. La cabecera X-Hash-SHA256 "
                    + "trae la huella almacenada para conciliar contra la copia de la EPSM.")
    public ResponseEntity<byte[]> descargarDocumento(
            @PathVariable Long id,
            @Parameter(description = "Adjunto a descargar", example = "PDF_RESULTADO")
            @RequestParam(defaultValue = "PDF_RESULTADO") TipoAdjuntoPsicofisicoEnum tipo) {

        ArchivoDescargaDTO archivo = resultadoService.descargarAdjunto(id, tipo);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.tipoMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(archivo.nombreArchivo()).build().toString())
                .header("X-Hash-SHA256", archivo.hashSha256())
                .body(archivo.contenido());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar el estado de procesamiento de un registro")
    public ResponseEntity<ApiResponse<ResultadoPsicofisicoResponseDTO>> cambiarEstado(
            @PathVariable Long id,
            @RequestParam @NotNull EstadoProcesamientoEnum estado,
            @RequestParam(required = false) String motivo) {

        return ResponseEntity.ok(ApiResponse.ok(
                resultadoService.cambiarEstadoProcesamiento(id, estado, motivo),
                "Estado actualizado"));
    }

    // ==================================================================
    // RF.OT7.6
    // ==================================================================

    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('psicofisico:auditar')")
    @Operation(summary = "Consultar el log de intentos de transmision",
            description = "Incluye los intentos fallidos, con el motivo del rechazo y la respuesta emitida.")
    public ResponseEntity<ApiResponse<PageResponse<LogTransmisionResponseDTO>>> listarLogs(
            @Valid @ModelAttribute LogTransmisionFiltroDTO filtro) {

        Page<LogTransmisionResponseDTO> pagina = logTransmisionService.listar(filtro);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.de(pagina)));
    }
}
