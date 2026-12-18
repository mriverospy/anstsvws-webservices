package py.gov.mitic.antsv.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.service.impl.CategoriaLicenciaValidacionServiceImpl;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaLicenciaValidacionServiceImplTest {

    private static final List<CategoriaLicenciaResponseDTO> CATALOGO = Stream.of(
                    "EXT", "MOT", "PAR", "PAS", "PBS", "PRA", "PRB", "PRC")
            .map(c -> CategoriaLicenciaResponseDTO.builder().codigo(c).descripcion(c).build())
            .toList();

    @Mock
    private CatalogoCategoriaLicenciaService catalogo;

    private CategoriaLicenciaValidacionServiceImpl validador;

    @BeforeEach
    void setUp() {
        validador = new CategoriaLicenciaValidacionServiceImpl(catalogo);
    }

    @ParameterizedTest
    @ValueSource(strings = {"MOT", "PAR", "PRB", "PBS", "PRA", "PAS", "PRC", "EXT"})
    @DisplayName("acepta las ocho categorias del catalogo")
    void aceptaCategoriasDelCatalogo(String codigo) {
        when(catalogo.listarVigentes()).thenReturn(CATALOGO);

        assertThat(validador.validar(codigo)).isEqualTo(codigo);
    }

    @Test
    @DisplayName("ignora espacios y mayusculas y devuelve el codigo canonico")
    void normalizaElCodigo() {
        when(catalogo.listarVigentes()).thenReturn(CATALOGO);

        assertThat(validador.validar("  pbs ")).isEqualTo("PBS");
    }

    @ParameterizedTest
    @ValueSource(strings = {"B1", "PR", "PARX", "XYZ"})
    @DisplayName("rechaza un codigo que no esta en el catalogo e informa los permitidos")
    void rechazaCodigoInexistente(String codigo) {
        when(catalogo.listarVigentes()).thenReturn(CATALOGO);

        assertThatThrownBy(() -> validador.validar(codigo))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("'" + codigo + "' no es valido")
                .hasMessageContaining("EXT, MOT, PAR, PAS, PBS, PRA, PRB, PRC");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("rechaza un codigo vacio sin lanzar NullPointerException")
    void rechazaVacio(String codigo) {
        when(catalogo.listarVigentes()).thenReturn(CATALOGO);

        assertThatThrownBy(() -> validador.validar(codigo))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    @DisplayName("una categoria dada de baja deja de aceptarse")
    void rechazaCategoriaInactiva() {
        // El catalogo solo devuelve activas: sin PRC en la lista, PRC se rechaza.
        when(catalogo.listarVigentes()).thenReturn(
                CATALOGO.stream().filter(c -> !"PRC".equals(c.getCodigo())).toList());

        assertThatThrownBy(() -> validador.validar("PRC"))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no es valido");
    }

    @Test
    @DisplayName("con el catalogo vacio rechaza todo con un mensaje explicito")
    void rechazaConCatalogoVacio() {
        when(catalogo.listarVigentes()).thenReturn(List.of());

        assertThatThrownBy(() -> validador.validar("PAR"))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no esta cargado");
    }
}
