package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import py.gov.mitic.antsv.dto.DummyFiltroDTO;
import py.gov.mitic.antsv.dto.DummyRequestDTO;
import py.gov.mitic.antsv.dto.DummyResponseDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.dto.common.PageResponse;
import py.gov.mitic.antsv.service.DummyService;

import java.net.URI;

/**
 * PLANTILLA DE CONTROLLER.
 * El controller solo valida, delega y arma la respuesta HTTP. Sin logica de negocio.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/dummies")
@RequiredArgsConstructor
@Tag(name = "Dummy", description = "Plantilla de CRUD de ejemplo")
public class DummyController {

    private final DummyService dummyService;

    @GetMapping
    @Operation(summary = "Listar con filtros y paginacion")
    @ApiResponses(@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado obtenido"))
    public ResponseEntity<ApiResponse<PageResponse<DummyResponseDTO>>> listar(
            @Valid @ModelAttribute DummyFiltroDTO filtro) {

        Page<DummyResponseDTO> pagina = dummyService.listar(filtro);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.de(pagina)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener por identificador")
    public ResponseEntity<ApiResponse<DummyResponseDTO>> obtener(
            @Parameter(description = "Identificador del registro", example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(dummyService.obtenerPorId(id)));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener por codigo")
    public ResponseEntity<ApiResponse<DummyResponseDTO>> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(ApiResponse.ok(dummyService.obtenerPorCodigo(codigo)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un nuevo registro")
    public ResponseEntity<ApiResponse<DummyResponseDTO>> crear(
            @Valid @RequestBody DummyRequestDTO request,
            UriComponentsBuilder uriBuilder) {

        DummyResponseDTO creado = dummyService.crear(request);
        URI ubicacion = uriBuilder.path("/api/v1/dummies/{id}")
                .buildAndExpand(creado.getId()).toUri();

        return ResponseEntity.created(ubicacion)
                .body(ApiResponse.ok(creado, "Registro creado correctamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un registro existente")
    public ResponseEntity<ApiResponse<DummyResponseDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DummyRequestDTO request) {

        return ResponseEntity.ok(
                ApiResponse.ok(dummyService.actualizar(id, request), "Registro actualizado correctamente"));
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Anular logicamente un registro")
    public ResponseEntity<ApiResponse<Void>> anular(@PathVariable Long id) {
        dummyService.anular(id);
        return ResponseEntity.ok(ApiResponse.<Void>ok(null, "Registro anulado correctamente"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar fisicamente un registro")
    public void eliminar(@PathVariable Long id) {
        dummyService.eliminar(id);
    }
}
