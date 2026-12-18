package py.gov.mitic.antsv.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import py.gov.mitic.antsv.config.PsicofisicoProperties;
import py.gov.mitic.antsv.dto.ArchivoAdjuntoDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;
import py.gov.mitic.antsv.enums.SexoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.exceptions.RecursoDuplicadoException;
import py.gov.mitic.antsv.mapper.ResultadoPsicofisicoMapper;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;
import py.gov.mitic.antsv.repository.DocumentoResultadoPsicofisicoRepository;
import py.gov.mitic.antsv.repository.ResultadoAptitudPsicofisicaRepository;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.security.AlcanceEpsm;
import py.gov.mitic.antsv.service.FirmaPdfValidacionService.FirmaPdfInfo;
import py.gov.mitic.antsv.service.NombreUbicacionService.NombresUbicacion;
import py.gov.mitic.antsv.service.impl.ResultadoPsicofisicoServiceImpl;
import py.gov.mitic.antsv.util.FechaUtil;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas de las validaciones de recepcion. La autorizacion por EPSM se apaga con
 * {@code validarEpsmDelToken=false} para aislar el contenido del payload.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResultadoPsicofisicoServiceImplTest {

    @Mock private ResultadoAptitudPsicofisicaRepository resultadoRepository;
    @Mock private DocumentoResultadoPsicofisicoRepository documentoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ResultadoPsicofisicoMapper mapper;
    @Mock private LogTransmisionService logTransmisionService;
    @Mock private AlcanceEpsm alcanceEpsm;
    // Mismo paquete que el test, no necesitan import.
    @Mock private UbicacionValidacionService ubicacionValidacionService;
    @Mock private NombreUbicacionService nombreUbicacionService;
    @Mock private CategoriaLicenciaValidacionService categoriaLicenciaValidacionService;
    @Mock private FirmaPdfValidacionService firmaPdfValidacionService;
    @Mock private NacionalidadValidacionService nacionalidadValidacionService;

    private ResultadoPsicofisicoServiceImpl service;

    @BeforeEach
    void setUp() {
        PsicofisicoProperties propiedades =
                new PsicofisicoProperties(10, 2, 48, 5, false, false);

        service = new ResultadoPsicofisicoServiceImpl(
                resultadoRepository, documentoRepository, usuarioRepository,
                mapper, logTransmisionService, propiedades, alcanceEpsm,
                ubicacionValidacionService, nombreUbicacionService,
                categoriaLicenciaValidacionService, nacionalidadValidacionService, firmaPdfValidacionService);

        // El mapper mock devolveria null y recibir() cortaria con NPE antes de llegar
        // a los adjuntos: por defecto devuelve una entidad vacia.
        when(mapper.aEntidad(any())).thenReturn(ResultadoAptitudPsicofisica.builder().build());

        // Un mock sin configurar devolveria null y firma.firmado() tiraria NPE:
        // por defecto el PDF viene firmado y verificado.
        when(firmaPdfValidacionService.verificar(any()))
                .thenReturn(new FirmaPdfInfo(true, NivelVerificacionFirmaEnum.CONFIANZA,
                        1, "Firmante Prueba", "CI1234567", "AC Prueba", "1A", null));

        // Un mock sin configurar devolveria null y borraria el codigo del payload:
        // por defecto el validador devuelve lo que recibe, como con un codigo valido.
        when(categoriaLicenciaValidacionService.validar(any()))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("rechaza un examen ya recibido por el mismo equipo")
    void rechazaDuplicado() {
        when(resultadoRepository.existsByCodigoEquipoRnmeAndCodigoExamen(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("ya fue recibido");
    }

    @Test
    @DisplayName("rechaza un adjunto que dice ser PDF pero no lo es")
    void rechazaArchivoQueNoEsPdf() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.getPdfResultado().setContenidoBase64(base64De("esto no es un pdf"));

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no tiene formato PDF");
    }

    @Test
    @DisplayName("rechaza cuando el hash declarado no coincide con el contenido")
    void rechazaHashQueNoCoincide() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.getPdfResultado().setHashSha256("0".repeat(64));

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("hash declarado");
    }

    @Test
    @DisplayName("exige el detalle de restricciones cuando el resultado las tiene")
    void exigeRestricciones() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.setResultadoFinal(ResultadoExamenEnum.APTO_CON_RESTRICCIONES);
        payload.setRestricciones(null);

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("restricciones");
    }

    @Test
    @DisplayName("rechaza un examen transmitido fuera del plazo permitido")
    void rechazaTransmisionAtrasada() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.setFechaHoraExamen(FechaUtil.ahora().minusDays(10));

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("plazo permitido");
    }

    @Test
    @DisplayName("rechaza una fecha de examen futura")
    void rechazaFechaFutura() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.setFechaHoraExamen(FechaUtil.ahora().plusHours(3));

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("futuro");
    }

    @Test
    @DisplayName("cada rechazo deja su entrada en el log de transmisiones")
    void auditaLosRechazos() {
        when(resultadoRepository.existsByCodigoEquipoRnmeAndCodigoExamen(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(RecursoDuplicadoException.class);

        verify(logTransmisionService).registrar(argThat(
                entrada -> Boolean.FALSE.equals(entrada.getExito())
                        && entrada.getEstadoHttp() == 409
                        && "EPSM-0012".equals(entrada.getCodigoEpsm())));
    }

    @Test
    @DisplayName("aborta la recepcion cuando un codigo de ubicacion no existe en el catalogo")
    void rechazaUbicacionInvalida() {
        doThrow(new NegocioException("El codigo de departamento '99' de la ubicacion del "
                + "equipo no existe en el catalogo (codigoDepartamentoEquipo)."))
                .when(ubicacionValidacionService).validar(any());

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no existe en el catalogo");

        // El rechazo se audita como 422, igual que el resto de las reglas de negocio.
        verify(logTransmisionService).registrar(argThat(
                entrada -> Boolean.FALSE.equals(entrada.getExito())
                        && entrada.getEstadoHttp() == 422));

        // Y corta antes de mapear la entidad, es decir antes de decodificar el PDF:
        // no tiene sentido gastar memoria en una transmision que igual se rechaza.
        verifyNoInteractions(mapper);
    }

    @Test
    @DisplayName("no consulta el catalogo si el examen ya habia sido recibido")
    void noValidaUbicacionSiEsDuplicado() {
        when(resultadoRepository.existsByCodigoEquipoRnmeAndCodigoExamen(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(RecursoDuplicadoException.class);

        // Fija el orden: un reintento por corte de red tiene que seguir respondiendo
        // 409 duplicado, aunque mientras tanto el codigo haya salido del catalogo.
        verifyNoInteractions(ubicacionValidacionService);
    }

    @Test
    @DisplayName("aborta la recepcion cuando la categoria de licencia no esta en el catalogo")
    void rechazaCategoriaLicenciaInvalida() {
        when(categoriaLicenciaValidacionService.validar(any()))
                .thenThrow(new NegocioException("El codigo de categoria de licencia 'B1' no es valido "
                        + "(codigoCategoriaLicencia). Valores permitidos: EXT, MOT, PAR"));

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("categoria de licencia");

        verify(logTransmisionService).registrar(argThat(
                entrada -> Boolean.FALSE.equals(entrada.getExito())
                        && entrada.getEstadoHttp() == 422));
        verifyNoInteractions(mapper);
    }

    @Test
    @DisplayName("rechaza un PDF cuya firma no supera la verificacion")
    void rechazaFirmaInvalida() {
        when(firmaPdfValidacionService.verificar(any()))
                .thenThrow(new NegocioException("El PDF del resultado fue modificado despues de firmarse"));

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("modificado despues de firmarse");

        // Se audita como 422 y no se graba nada.
        verify(logTransmisionService).registrar(argThat(
                entrada -> Boolean.FALSE.equals(entrada.getExito())
                        && entrada.getEstadoHttp() == 422));
        verify(resultadoRepository, never()).save(any());
    }

    @Test
    @DisplayName("guarda el codigo de categoria canonico que devuelve el validador")
    void guardaCategoriaNormalizada() {
        ResultadoPsicofisicoRequestDTO payload = payloadValido();
        payload.setCodigoCategoriaLicencia(" par ");
        when(categoriaLicenciaValidacionService.validar(" par ")).thenReturn("PAR");
        // Se corta en el mapper: solo interesa lo que le llega.
        when(mapper.aEntidad(any())).thenThrow(new IllegalStateException("fin de la prueba"));

        assertThatThrownBy(() -> service.recibir(payload, null))
                .isInstanceOf(IllegalStateException.class);

        verify(mapper).aEntidad(argThat(r -> "PAR".equals(r.getCodigoCategoriaLicencia())));
    }

    @Test
    @DisplayName("no valida la categoria si el examen ya habia sido recibido")
    void noValidaCategoriaSiEsDuplicado() {
        when(resultadoRepository.existsByCodigoEquipoRnmeAndCodigoExamen(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.recibir(payloadValido(), null))
                .isInstanceOf(RecursoDuplicadoException.class);

        verifyNoInteractions(categoriaLicenciaValidacionService);
    }

    @Test
    @DisplayName("el detalle trae el nombre de departamento y distrito del evaluado y del equipo")
    void completaNombresDeUbicacion() {
        prepararDetalle("11", "1101", "11", "9999");
        when(nombreUbicacionService.nombresVigentes()).thenReturn(new NombresUbicacion(
                Map.of("11", "Central"),
                Map.of("11", Map.of("1101", "Aregua"))));

        ResultadoPsicofisicoResponseDTO dto = service.obtenerPorId(1L);

        assertThat(dto.getNombreDepartamento()).isEqualTo("Central");
        assertThat(dto.getNombreDistrito()).isEqualTo("Aregua");
        assertThat(dto.getNombreDepartamentoEquipo()).isEqualTo("Central");
        // Distrito fuera del catalogo: sin nombre, la pantalla muestra el codigo.
        assertThat(dto.getNombreDistritoEquipo()).isNull();
        assertThat(dto.getCodigoDistritoEquipo()).isEqualTo("9999");
    }

    @Test
    @DisplayName("si el catalogo falla, la consulta responde igual con los codigos")
    void consultaSinCatalogoDevuelveCodigos() {
        prepararDetalle("11", "1101", "11", "1101");
        when(nombreUbicacionService.nombresVigentes()).thenThrow(new IllegalStateException("cache caido"));

        ResultadoPsicofisicoResponseDTO dto = service.obtenerPorId(1L);

        assertThat(dto.getCodigoDepartamento()).isEqualTo("11");
        assertThat(dto.getNombreDepartamento()).isNull();
        assertThat(dto.getNombreDistrito()).isNull();
    }

    // ------------------------------------------------------------------

    /** El repositorio devuelve una entidad cualquiera y el mapper, un DTO con esos codigos. */
    private void prepararDetalle(String depto, String distrito, String deptoEquipo, String distritoEquipo) {
        ResultadoAptitudPsicofisica entidad = ResultadoAptitudPsicofisica.builder().build();
        when(resultadoRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(mapper.aDto(entidad)).thenReturn(ResultadoPsicofisicoResponseDTO.builder()
                .id(1L)
                .codigoDepartamento(depto)
                .codigoDistrito(distrito)
                .codigoDepartamentoEquipo(deptoEquipo)
                .codigoDistritoEquipo(distritoEquipo)
                .build());
    }

    private ResultadoPsicofisicoRequestDTO payloadValido() {
        return ResultadoPsicofisicoRequestDTO.builder()
                .codigoExamen("EPSM001-2026-0000123")
                .codigoEpsm("EPSM-0012")
                .codigoEquipoRnme("RNME-EQ-00345")
                .numeroSerieEquipo("SN-PSF-2024-99871")
                .resolucionNumero("1245")
                .resolucionAnio(2025)
                .fechaHoraExamen(FechaUtil.ahora().minusMinutes(10))
                .evaluadoTipoDocumento(TipoDocumentoEnum.CEDULA)
                .evaluadoNroDocumento("4567890")
                .evaluadoNombreCompleto("Maria Fernanda Gonzalez")
                .evaluadoSexo(SexoEnum.FEMENINO)
                .codigoDepartamento("11")
                .codigoDistrito("1101")
                .codigoDepartamentoEquipo("11")
                .codigoDistritoEquipo("1101")
                .resultadoFinal(ResultadoExamenEnum.APTO)
                .codigoCategoriaLicencia("PAR")
                .codigoEmpresaEvaluadora("EMP-00987")
                .referenciaUbicacionEmpresa("Avda. Mariscal Lopez 1234, Asuncion")
                .evaluadorNroDocumento("3214567")
                .evaluadorNombreCompleto("Carlos Alberto Benitez")
                .medicoNombreCompleto("Laura Beatriz Ramirez")
                .medicoRegistroProfesional("RP-12345")
                .pdfResultado(ArchivoAdjuntoDTO.builder()
                        .nombreArchivo("resultado.pdf")
                        .tipoMime("application/pdf")
                        .contenidoBase64(base64De("%PDF-1.7\n1 0 obj\n<< /Type /Catalog >>\n%%EOF"))
                        .build())
                .build();
    }

    private String base64De(String contenido) {
        return Base64.getEncoder().encodeToString(contenido.getBytes(StandardCharsets.UTF_8));
    }
}