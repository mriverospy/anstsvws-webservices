package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.service.CatalogoCategoriaLicenciaService;

import java.util.List;

/**
 * Catalogo de categorias de licencia, solo lectura.
 *
 * <p>No hay POST/PUT/DELETE: las categorias se cargan por migracion. Si el
 * mantenimiento pasa a hacerse por pantalla, cada escritura tiene que llamar a
 * {@code refrescarCache()} o el validador sigue con la version vieja hasta que
 * expire el cache.</p>
 */
@RestController
@RequestMapping("/api/v1/categorias-licencia")
@RequiredArgsConstructor
@Tag(name = "Categorias de licencia", description = "Catalogo de categorias de licencia de conducir")
public class CategoriaLicenciaController {

    private final CatalogoCategoriaLicenciaService catalogo;

    @GetMapping
    @Operation(summary = "Listar las categorias de licencia vigentes")
    public ResponseEntity<ApiResponse<List<CategoriaLicenciaResponseDTO>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(catalogo.listarVigentes()));
    }

    @PostMapping("/cache/refrescar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Invalidar el cache del catalogo tras modificar la tabla")
    public ResponseEntity<ApiResponse<Void>> refrescarCache() {
        catalogo.refrescarCache();
        return ResponseEntity.ok(ApiResponse.ok(null, "Cache de categorias de licencia invalidado"));
    }
}
