package py.gov.mitic.antsv.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import py.gov.mitic.antsv.dto.UsuarioRequestDTO;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.model.Rol;
import py.gov.mitic.antsv.model.Usuario;
import py.gov.mitic.antsv.repository.RolRepository;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.service.impl.UsuarioAdminServiceImpl;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioAdminServiceImplTest {

    @Mock private UsuarioRepository usuarios;
    @Mock private RolRepository roles;
    @Mock private PasswordEncoder encoder;
    private UsuarioAdminServiceImpl servicio;

    @BeforeEach
    void preparar() {
        servicio = new UsuarioAdminServiceImpl(usuarios, roles, encoder);
    }

    @Test
    void crearCuentaEpsmGuardaPasswordCodificadaYPerfil() {
        UsuarioRequestDTO request = solicitud();
        Rol rol = Rol.builder().codigo("ROLE_EPSM").estado(EstadoEnum.ACTIVO).build();
        when(roles.findByCodigo("ROLE_EPSM")).thenReturn(Optional.of(rol));
        when(encoder.encode("clave-prueba")).thenReturn("hash-bcrypt");
        when(usuarios.saveAndFlush(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        var resultado = servicio.crear(request);

        assertEquals("EPSM-0012", resultado.codigoEpsm());
        assertEquals(Set.of("ROLE_EPSM"), resultado.roles());
        verify(encoder).encode("clave-prueba");
    }

    @Test
    void rechazaCuentaEpsmSinCodigo() {
        UsuarioRequestDTO request = solicitud();
        request.setCodigoEpsm(null);

        assertThrows(NegocioException.class, () -> servicio.crear(request));
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test
    void rechazaMezclaDeRolesInternosYEpsm() {
        UsuarioRequestDTO request = solicitud();
        request.setRoles(Set.of("ROLE_EPSM", "ROLE_ADMIN"));

        assertThrows(NegocioException.class, () -> servicio.crear(request));
        verify(usuarios, never()).saveAndFlush(any());
    }

    private UsuarioRequestDTO solicitud() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        request.setUsername("epsm.prueba");
        request.setNombre("Centro");
        request.setApellido("Prueba");
        request.setEmail("prueba@example.com");
        request.setCodigoEpsm("EPSM-0012");
        request.setRoles(Set.of("ROLE_EPSM"));
        request.setEstado(EstadoEnum.ACTIVO);
        request.setPassword("clave-prueba");
        return request;
    }
}
