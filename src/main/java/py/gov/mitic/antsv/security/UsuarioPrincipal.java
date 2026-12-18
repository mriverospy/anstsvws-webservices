package py.gov.mitic.antsv.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.Rol;
import py.gov.mitic.antsv.model.Usuario;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Usuario autenticado tal como lo ve Spring Security.
 *
 * <p>Las autoridades vienen de dos fuentes y conviven:</p>
 * <ul>
 *   <li>el codigo del rol, que empieza con {@code ROLE_} -> {@code hasRole('ADMIN')}</li>
 *   <li>el codigo de cada permiso del rol, con formato {@code recurso:accion}
 *       -> {@code hasAuthority('usuarios:ver')}</li>
 * </ul>
 *
 * <p>{@code codigoEpsm} acota las consultas del modulo psicofisico (ver {@link AlcanceEpsm}).
 * Como el filtro JWT relee el usuario en cada request, un cambio de EPSM tiene efecto
 * inmediato.</p>
 */
@Getter
public class UsuarioPrincipal implements UserDetails {

    public static final String PREFIJO_ROL = "ROLE_";

    private final Long id;
    private final String username;
    private final String password;
    private final String nombreCompleto;
    private final String email;
    private final boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;
    private final String codigoEpsm;

    /** Constructor sin EPSM: se conserva para los tests existentes. */
    public UsuarioPrincipal(Long id, String username, String password, String nombreCompleto,
                            String email, boolean activo,
                            Collection<? extends GrantedAuthority> authorities) {
        this(id, username, password, nombreCompleto, email, activo, authorities, null);
    }

    public UsuarioPrincipal(Long id, String username, String password, String nombreCompleto,
                            String email, boolean activo,
                            Collection<? extends GrantedAuthority> authorities,
                            String codigoEpsm) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.activo = activo;
        this.authorities = authorities;
        this.codigoEpsm = codigoEpsm;
    }

    public static UsuarioPrincipal de(Usuario usuario) {
        Set<SimpleGrantedAuthority> autoridades = new LinkedHashSet<>();

        for (Rol rol : usuario.getRoles()) {
            if (!EstadoEnum.ACTIVO.equals(rol.getEstado())) {
                continue;
            }
            autoridades.add(new SimpleGrantedAuthority(rol.getCodigo()));
            rol.getPermisos().stream()
                    .filter(permiso -> EstadoEnum.ACTIVO.equals(permiso.getEstado()))
                    .forEach(permiso -> autoridades.add(new SimpleGrantedAuthority(permiso.getCodigo())));
        }

        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getPassword(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                EstadoEnum.ACTIVO.equals(usuario.getEstado()),
                List.copyOf(autoridades),
                usuario.getCodigoEpsm());
    }

    /** Autoridades que representan roles ({@code ROLE_*}). */
    public List<String> getRoles() {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(autoridad -> autoridad.startsWith(PREFIJO_ROL))
                .toList();
    }

    /** Autoridades que representan permisos finos ({@code recurso:accion}). */
    public List<String> getPermisos() {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(autoridad -> !autoridad.startsWith(PREFIJO_ROL))
                .toList();
    }

    @Override
    public boolean isAccountNonExpired() {
        return activo;
    }

    @Override
    public boolean isAccountNonLocked() {
        return activo;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return activo;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
