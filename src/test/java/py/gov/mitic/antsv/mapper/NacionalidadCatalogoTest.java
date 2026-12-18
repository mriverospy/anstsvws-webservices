package py.gov.mitic.antsv.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import py.gov.mitic.antsv.controller.UbicacionController;
import py.gov.mitic.antsv.dto.NacionalidadResponseDTO;
import py.gov.mitic.antsv.model.Nacionalidad;
import py.gov.mitic.antsv.model.Pais;
import py.gov.mitic.antsv.service.CatalogoUbicacionService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NacionalidadCatalogoTest {
    @Test
    void devuelveIdentificadoresYDescripcionDelPais() {
        Pais pais = Pais.builder().idPais(1).descripcion("PARAGUAY").build();
        Nacionalidad nacionalidad = new Nacionalidad(7, pais, "PARAGUAYA", true);
        NacionalidadResponseDTO dto = Mappers.getMapper(UbicacionMapper.class).aDto(nacionalidad);
        CatalogoUbicacionService catalogo = mock(CatalogoUbicacionService.class);
        when(catalogo.listarNacionalidades()).thenReturn(List.of(dto));

        NacionalidadResponseDTO respuesta = new UbicacionController(catalogo)
                .listarNacionalidades().getBody().getDatos().get(0);
        assertEquals(7, respuesta.getIdNacionalidad());
        assertEquals("PARAGUAYA", respuesta.getDescripcion());
        assertEquals(1, respuesta.getIdPais());
        assertEquals("PARAGUAY", respuesta.getDescripcionPais());
    }
}
