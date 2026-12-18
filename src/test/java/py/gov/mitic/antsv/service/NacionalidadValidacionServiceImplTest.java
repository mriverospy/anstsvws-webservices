package py.gov.mitic.antsv.service;

import org.junit.jupiter.api.Test;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.model.Nacionalidad;
import py.gov.mitic.antsv.repository.NacionalidadRepository;
import py.gov.mitic.antsv.service.impl.NacionalidadValidacionServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NacionalidadValidacionServiceImplTest {
    private final NacionalidadRepository repository = mock(NacionalidadRepository.class);
    private final NacionalidadValidacionServiceImpl service = new NacionalidadValidacionServiceImpl(repository);

    @Test
    void devuelveDescripcionCanonicaSinEspacios() {
        when(repository.findByDescripcionIgnoreCaseAndActivoTrue("paraguaya"))
                .thenReturn(Optional.of(new Nacionalidad(1, null, "PARAGUAYA", true)));
        assertEquals("PARAGUAYA", service.validar(" paraguaya "));
    }

    @Test
    void rechazaNacionalidadAusenteOInactiva() {
        assertThrows(NegocioException.class, () -> service.validar("desconocida"));
    }
}
