package py.gov.mitic.antsv.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.service.CatalogoUbicacionService.CodigosUbicacion;
import py.gov.mitic.antsv.service.impl.UbicacionValidacionServiceImpl;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Pruebas del validador de codigos geograficos.
 *
 * <p>El catalogo se simula: lo que se prueba es la maquina de reglas
 * (obligatoriedad del par del equipo, opcionalidad del par del evaluado,
 * pertenencia distrito-departamento y acumulacion de errores), no el acceso a
 * datos.</p>
 */
@ExtendWith(MockitoExtension.class)
class UbicacionValidacionServiceImplTest {

    @Mock
    private CatalogoUbicacionService catalogoUbicacionService;

    @InjectMocks
    private UbicacionValidacionServiceImpl validador;

    private CodigosUbicacion catalogo;

    @BeforeEach
    void prepararCatalogo() {
        // Central (11) con los distritos 1101 y 1102; Asuncion (0) con el 1.
        catalogo = new CodigosUbicacion(
                Set.of("11", "0"),
                Map.of("11", Set.of("1101", "1102"),
                        "0", Set.of("1")),
                Set.of("1101", "1102", "1"));
    }

    private ResultadoPsicofisicoRequestDTO payload(String depto, String distrito,
                                                   String deptoEquipo, String distritoEquipo) {
        return ResultadoPsicofisicoRequestDTO.builder()
                .codigoDepartamento(depto)
                .codigoDistrito(distrito)
                .codigoDepartamentoEquipo(deptoEquipo)
                .codigoDistritoEquipo(distritoEquipo)
                .build();
    }

    @Test
    @DisplayName("Acepta el payload cuando los cuatro codigos son validos")
    void aceptaCodigosValidos() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatCode(() -> validador.validar(payload("11", "1101", "11", "1102")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("El par del evaluado es opcional: sin el par, el payload pasa")
    void aceptaSinCodigosDelEvaluado() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatCode(() -> validador.validar(payload(null, null, "11", "1101")))
                .doesNotThrowAnyException();
        assertThatCode(() -> validador.validar(payload("", "  ", "11", "1101")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Los ceros a la izquierda no cambian el resultado")
    void toleraCerosALaIzquierda() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatCode(() -> validador.validar(payload("011", "01101", "0011", "1101")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("El par del equipo es obligatorio")
    void rechazaSinCodigosDelEquipo() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatThrownBy(() -> validador.validar(payload("11", "1101", null, null)))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("obligatorios");
    }

    @Test
    @DisplayName("Un distrito sin su departamento se rechaza: no se puede verificar solo")
    void rechazaParIncompleto() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatThrownBy(() -> validador.validar(payload(null, "1101", "11", "1101")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("codigoDepartamento");
    }

    @Test
    @DisplayName("Rechaza un departamento que no existe en el catalogo")
    void rechazaDepartamentoInexistente() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatThrownBy(() -> validador.validar(payload("11", "1101", "99", "1101")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("'99'");
    }

    @Test
    @DisplayName("Rechaza un distrito que existe pero en otro departamento")
    void rechazaDistritoDeOtroDepartamento() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatThrownBy(() -> validador.validar(payload("11", "1101", "0", "1101")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no pertenece al departamento");
    }

    @Test
    @DisplayName("Informa todos los errores juntos, no solo el primero")
    void acumulaErrores() {
        when(catalogoUbicacionService.codigosVigentes()).thenReturn(catalogo);

        assertThatThrownBy(() -> validador.validar(payload("98", "9999", "99", "8888")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("'98'")
                .hasMessageContaining("'9999'")
                .hasMessageContaining("'99'")
                .hasMessageContaining("'8888'");
    }

    @Test
    @DisplayName("Con el catalogo vacio corta con un mensaje que explica la causa")
    void rechazaCatalogoVacio() {
        when(catalogoUbicacionService.codigosVigentes())
                .thenReturn(new CodigosUbicacion(Set.of(), Map.of(), Set.of()));

        assertThatThrownBy(() -> validador.validar(payload("11", "1101", "11", "1101")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no esta cargado");
    }
}
