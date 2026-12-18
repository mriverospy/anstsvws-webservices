package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.security.UsuarioPrincipal;

import java.io.Serializable;
import java.util.List;

/**
 * Datos de sesion que consume el front para armar el menu y habilitar acciones.
 * Nunca incluye la clave ni el hash.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "UsuarioAutenticadoDTO", description = "Usuario de la sesion actual")
public class UsuarioAutenticadoDTO implements Serializable {

    @Schema(description = "Identificador del usuario", example = "1")
    private Long id;

    @Schema(description = "Nombre de usuario", example = "admin")
    private String username;

    @Schema(description = "Nombre y apellido", example = "Administrador del Sistema")
    private String nombreCompleto;

    @Schema(description = "Correo electronico", example = "admin@mitic.gov.py")
    private String email;

    @Schema(description = "EPSM a la que pertenece. Ausente para funcionarios de la ANTSV",
            example = "EPSM-0012")
    private String codigoEpsm;

    @Schema(description = "Roles asignados", example = "[\"ROLE_ADMIN\"]")
    private List<String> roles;

    @Schema(description = "Permisos efectivos", example = "[\"usuarios:ver\",\"usuarios:editar\"]")
    private List<String> permisos;

    public static UsuarioAutenticadoDTO de(UsuarioPrincipal principal) {
        return UsuarioAutenticadoDTO.builder()
                .id(principal.getId())
                .username(principal.getUsername())
                .nombreCompleto(principal.getNombreCompleto())
                .email(principal.getEmail())
                .codigoEpsm(principal.getCodigoEpsm())
                .roles(principal.getRoles())
                .permisos(principal.getPermisos())
                .build();
    }
}
