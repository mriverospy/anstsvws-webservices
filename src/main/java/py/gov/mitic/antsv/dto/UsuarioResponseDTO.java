package py.gov.mitic.antsv.dto;

import py.gov.mitic.antsv.enums.EstadoEnum;

import java.util.Set;

/** Datos de una cuenta; nunca contiene la contrasena. */
public record UsuarioResponseDTO(Long id, String username, String nombre, String apellido,
                                 String email, String documento, String codigoEpsm,
                                 EstadoEnum estado, Set<String> roles) {
}
