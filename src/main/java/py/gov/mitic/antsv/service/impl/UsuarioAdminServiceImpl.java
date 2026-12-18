package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.gov.mitic.antsv.dto.RolResponseDTO;
import py.gov.mitic.antsv.dto.UsuarioRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioResponseDTO;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.exceptions.RecursoNoEncontradoException;
import py.gov.mitic.antsv.model.Rol;
import py.gov.mitic.antsv.model.Usuario;
import py.gov.mitic.antsv.repository.RolRepository;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.security.UsuarioActual;
import py.gov.mitic.antsv.service.UsuarioAdminService;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioAdminServiceImpl implements UsuarioAdminService {

    private static final Set<String> PERFILES = Set.of("ROLE_ADMIN", "ROLE_USER", "ROLE_EPSM",
            "ROLE_EPSM_CONSULTA", "ROLE_EPSM_AUDITOR");

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<RolResponseDTO> listarRoles() {
        return roles.findAll().stream()
                .filter(rol -> rol.getEstado() == EstadoEnum.ACTIVO && PERFILES.contains(rol.getCodigo()))
                .sorted(Comparator.comparing(Rol::getCodigo))
                .map(rol -> new RolResponseDTO(rol.getCodigo(), rol.getDescripcion()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioResponseDTO> listar(int pagina, int tamanio) {
        return usuarios.findAll(PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanio, 1), 100),
                Sort.by("username"))).map(this::aDto);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtener(Long id) {
        return aDto(buscar(id));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO request) {
        validarPassword(request.getPassword(), true);
        Usuario usuario = new Usuario();
        aplicarDatos(usuario, request);
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        return aDto(usuarios.saveAndFlush(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO editar(Long id, UsuarioRequestDTO request) {
        Usuario usuario = buscar(id);
        if (esUsuarioActual(id) && (!request.getRoles().contains("ROLE_ADMIN")
                || request.getEstado() != EstadoEnum.ACTIVO
                || !usuario.getUsername().equals(request.getUsername()))) {
            throw new NegocioException("No puede desactivar, renombrar ni quitar el rol administrador a su propia cuenta");
        }
        validarPassword(request.getPassword(), false);
        aplicarDatos(usuario, request);
        if (request.getPassword() != null) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return aDto(usuarios.saveAndFlush(usuario));
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        if (esUsuarioActual(id)) {
            throw new NegocioException("No puede desactivar su propia cuenta");
        }
        Usuario usuario = buscar(id);
        usuario.setEstado(EstadoEnum.INACTIVO);
        usuarios.save(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private boolean esUsuarioActual(Long id) {
        return UsuarioActual.id().filter(id::equals).isPresent();
    }

    private void validarPassword(String password, boolean obligatorio) {
        if (password == null) {
            if (obligatorio) throw new NegocioException("La contrasena es obligatoria");
            return;
        }
        // BCrypt solo procesa hasta 72 bytes, que no siempre equivalen a 72 caracteres.
        if (password.isBlank() || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new NegocioException("La contrasena debe tener al menos 8 caracteres y como maximo 72 bytes");
        }
    }

    private void aplicarDatos(Usuario usuario, UsuarioRequestDTO request) {
        if (request.getEstado() != EstadoEnum.ACTIVO && request.getEstado() != EstadoEnum.INACTIVO) {
            throw new NegocioException("Estado no admitido");
        }
        if (!PERFILES.containsAll(request.getRoles())) {
            throw new NegocioException("Perfil no admitido");
        }
        boolean epsm = request.getRoles().stream().anyMatch(rol -> rol.startsWith("ROLE_EPSM"));
        if (epsm && (request.getCodigoEpsm() == null || request.getCodigoEpsm().isBlank())) {
            throw new NegocioException("El codigo EPSM es obligatorio para perfiles EPSM");
        }
        if (epsm && request.getRoles().stream().anyMatch(rol -> !rol.startsWith("ROLE_EPSM"))) {
            throw new NegocioException("No se pueden combinar perfiles EPSM con perfiles internos");
        }
        if (!epsm && request.getCodigoEpsm() != null && !request.getCodigoEpsm().isBlank()) {
            throw new NegocioException("Los perfiles internos no deben tener codigo EPSM");
        }
        usuarios.findByUsernameIgnoreCase(request.getUsername().trim())
                .filter(existente -> !Objects.equals(existente.getId(), usuario.getId()))
                .ifPresent(existente -> { throw new NegocioException("El usuario ya existe"); });
        usuarios.findByEmailIgnoreCase(request.getEmail().trim())
                .filter(existente -> !Objects.equals(existente.getId(), usuario.getId()))
                .ifPresent(existente -> { throw new NegocioException("El correo ya existe"); });
        Set<Rol> asignados = request.getRoles().stream()
                .map(codigo -> roles.findByCodigo(codigo).filter(rol -> rol.getEstado() == EstadoEnum.ACTIVO)
                        .orElseThrow(() -> new NegocioException("Perfil no disponible: " + codigo)))
                .collect(Collectors.toSet());
        usuario.setUsername(request.getUsername().trim());
        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setEmail(request.getEmail().trim());
        usuario.setDocumento(request.getDocumento());
        usuario.setCodigoEpsm(epsm ? request.getCodigoEpsm().trim() : null);
        usuario.setEstado(request.getEstado());
        usuario.setRoles(asignados);
    }

    private UsuarioResponseDTO aDto(Usuario usuario) {
        Set<String> codigos = usuario.getRoles().stream().map(Rol::getCodigo).collect(Collectors.toSet());
        return new UsuarioResponseDTO(usuario.getId(), usuario.getUsername(), usuario.getNombre(),
                usuario.getApellido(), usuario.getEmail(), usuario.getDocumento(), usuario.getCodigoEpsm(),
                usuario.getEstado(), codigos);
    }
}
