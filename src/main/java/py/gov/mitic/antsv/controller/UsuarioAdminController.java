package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import py.gov.mitic.antsv.dto.RolResponseDTO;
import py.gov.mitic.antsv.dto.UsuarioRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioResponseDTO;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.dto.common.PageResponse;
import py.gov.mitic.antsv.service.UsuarioAdminService;

import java.util.List;

/** Administracion de cuentas y perfiles por usuarios administradores. */
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Administracion de usuarios")
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioService;

    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('roles:ver')")
    @Operation(summary = "Listar perfiles disponibles")
    public ResponseEntity<ApiResponse<List<RolResponseDTO>>> listarRoles() {
        return ResponseEntity.ok(ApiResponse.ok(usuarioService.listarRoles()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('usuarios:ver')")
    @Operation(summary = "Listar usuarios")
    public ResponseEntity<ApiResponse<PageResponse<UsuarioResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.de(usuarioService.listar(pagina, tamanio))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('usuarios:ver')")
    @Operation(summary = "Obtener un usuario")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(usuarioService.obtener(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('usuarios:crear') and hasAuthority('roles:asignar')")
    @Operation(summary = "Crear un usuario")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> crear(@Valid @RequestBody UsuarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(usuarioService.crear(request), "Usuario creado"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('usuarios:editar') and hasAuthority('roles:asignar')")
    @Operation(summary = "Modificar un usuario")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> editar(@PathVariable Long id,
                                                                   @Valid @RequestBody UsuarioRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.ok(usuarioService.editar(id, request), "Usuario actualizado"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('usuarios:anular')")
    @Operation(summary = "Desactivar un usuario")
    public ResponseEntity<ApiResponse<Void>> desactivar(@PathVariable Long id) {
        usuarioService.desactivar(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Usuario desactivado"));
    }
}
