package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import py.gov.mitic.antsv.dto.CiudadResponseDTO;
import py.gov.mitic.antsv.dto.DepartamentoResponseDTO;
import py.gov.mitic.antsv.dto.PaisResponseDTO;
import py.gov.mitic.antsv.dto.NacionalidadResponseDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.service.CatalogoUbicacionService;

import java.util.List;

/**
 * Catalogo geografico, de solo lectura.
 *
 * <p>No hay POST/PUT/DELETE a proposito: el catalogo se carga por migracion desde la
 * fuente oficial. Si el mantenimiento pasa a hacerse por pantalla hay que agregar
 * los {@code *RequestDTO}, los metodos de escritura en el service y llamar a
 * {@code refrescarCache()} despues de cada cambio, o el validador seguira usando la
 * version vieja hasta que expire el cache.</p>
 *
 * <p>Los listados no van paginados: son catalogos chicos y el frontend los usa para
 * poblar combos.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ubicaciones")
@RequiredArgsConstructor
@Tag(name = "Ubicaciones", description = "Catalogo de paises, departamentos y ciudades")
public class UbicacionController {

    private final CatalogoUbicacionService catalogoUbicacionService;

    @GetMapping("/paises")
    @Operation(summary = "Listar paises")
    public ResponseEntity<ApiResponse<List<PaisResponseDTO>>> listarPaises() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoUbicacionService.listarPaises()));
    }

    @GetMapping("/nacionalidades")
    @Operation(summary = "Listar nacionalidades vigentes",
            description = "Devuelve el identificador, la descripcion y el pais de cada nacionalidad activa. "
                    + "La descripcion es el valor que se envia en evaluadoNacionalidad.")
    public ResponseEntity<ApiResponse<List<NacionalidadResponseDTO>>> listarNacionalidades() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoUbicacionService.listarNacionalidades()));
    }

    @GetMapping("/departamentos")
    @Operation(summary = "Listar departamentos, opcionalmente filtrados por pais")
    public ResponseEntity<ApiResponse<List<DepartamentoResponseDTO>>> listarDepartamentos(
            @Parameter(description = "Identificador del pais; si se omite devuelve todos", example = "1")
            @RequestParam(required = false) Integer idPais) {

        return ResponseEntity.ok(ApiResponse.ok(
                catalogoUbicacionService.listarDepartamentos(idPais)));
    }

    @GetMapping("/ciudades")
    @Operation(summary = "Listar las ciudades (distritos) de un departamento")
    public ResponseEntity<ApiResponse<List<CiudadResponseDTO>>> listarCiudades(
            @Parameter(description = "Identificador del departamento", example = "11", required = true)
            @RequestParam Integer idDepartamento) {

        return ResponseEntity.ok(ApiResponse.ok(
                catalogoUbicacionService.listarCiudades(idDepartamento)));
    }

    @PostMapping("/cache/refrescar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Invalidar el cache del catalogo tras una recarga de datos")
    public ResponseEntity<ApiResponse<Void>> refrescarCache() {
        catalogoUbicacionService.refrescarCache();
        return ResponseEntity.ok(ApiResponse.ok(null, "Cache del catalogo invalidado"));
    }
}
