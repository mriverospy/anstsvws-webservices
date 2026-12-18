package py.gov.mitic.antsv.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import py.gov.mitic.antsv.enums.EstadoEnum;

import java.util.Set;

/** Datos administrables de una cuenta. La clave solo se envia al crearla o cambiarla. */
@Data
public class UsuarioRequestDTO {
    @NotBlank @Size(max = 60) @Pattern(regexp = "^[A-Za-z0-9._@-]+$")
    private String username;
    @NotBlank @Size(max = 120)
    private String nombre;
    @NotBlank @Size(max = 120)
    private String apellido;
    @NotBlank @Email @Size(max = 150)
    private String email;
    @Size(max = 30)
    private String documento;
    @Size(max = 30)
    private String codigoEpsm;
    @NotEmpty
    private Set<@NotBlank String> roles;
    @NotNull
    private EstadoEnum estado;
    @Size(min = 8, max = 72)
    private String password;
}
