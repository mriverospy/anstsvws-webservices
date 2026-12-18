package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;
import py.gov.mitic.antsv.enums.SexoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;
import py.gov.mitic.antsv.enums.ResultadoTestEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


/**
 * Vista del registro para las consultas de la ANTSV. No incluye binarios: el PDF se
 * baja por {@code GET /api/v1/resultados-psicofisicos/{id}/documento}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ResultadoPsicofisicoResponseDTO", description = "Resultado de aptitud psicofisica")
public class ResultadoPsicofisicoResponseDTO implements Serializable {

    @Schema(description = "Identificador del registro", example = "84213",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Codigo del examen", example = "EPSM001-2026-0000123")
    private String codigoExamen;

    private String codigoEpsm;
    private String codigoEquipoRnme;
    private String numeroSerieEquipo;
    private String resolucionNumero;
    private Integer resolucionAnio;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fechaHoraExamen;

    private TipoDocumentoEnum evaluadoTipoDocumento;

    @Schema(description = "Numero de documento del evaluado", example = "4567890")
    private String evaluadoNroDocumento;

    private String evaluadoNombreCompleto;
    private SexoEnum evaluadoSexo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate evaluadoFechaNacimiento;

    private String evaluadoNacionalidad;

    @Schema(description = "Dato 8. Departamento del domicilio del evaluado", example = "11")
    private String codigoDepartamento;

    @Schema(description = "Nombre del departamento del domicilio, segun el catalogo. "
            + "Ausente si el codigo no esta en el catalogo.",
            example = "Central", accessMode = Schema.AccessMode.READ_ONLY)
    private String nombreDepartamento;

    @Schema(description = "Dato 9. Distrito del domicilio del evaluado", example = "1101")
    private String codigoDistrito;

    @Schema(description = "Nombre del distrito del domicilio, segun el catalogo. "
            + "Ausente si el codigo no esta en el catalogo.",
            example = "Areguá", accessMode = Schema.AccessMode.READ_ONLY)
    private String nombreDistrito;

    @Schema(description = "Departamento donde opera el equipo", example = "11")
    private String codigoDepartamentoEquipo;

    @Schema(description = "Nombre del departamento donde opera el equipo",
            example = "Central", accessMode = Schema.AccessMode.READ_ONLY)
    private String nombreDepartamentoEquipo;

    @Schema(description = "Distrito donde opera el equipo", example = "1101")
    private String codigoDistritoEquipo;

    @Schema(description = "Nombre del distrito donde opera el equipo",
            example = "Areguá", accessMode = Schema.AccessMode.READ_ONLY)
    private String nombreDistritoEquipo;

    private ResultadoExamenEnum resultadoFinal;

    @Schema(description = "Descripcion legible del resultado", example = "Apto")
    private String resultadoDescripcion;

    private String restricciones;
    private String observaciones;
    private String codigoCategoriaLicencia;
    private String codigoEmpresaEvaluadora;
    private String referenciaUbicacionEmpresa;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String evaluadorNroDocumento;
    private String evaluadorNombreCompleto;
    private String medicoNombreCompleto;
    private String medicoRegistroProfesional;
    private String urlDocumento;

    @Schema(description = "Resultado del test de vision", example = "APROBADO")
    private ResultadoTestEnum testVision;

    @Schema(description = "Resultado del test de audicion", example = "APROBADO")
    private ResultadoTestEnum testAudicion;

    private ResultadoTestEnum testBimotricidad;
    private ResultadoTestEnum testReaccionSimple;
    private ResultadoTestEnum testReaccionesMultiples;
    private ResultadoTestEnum testAnticipacion;
    private ResultadoTestEnum testPunteoLahy;
    private ResultadoTestEnum testResistenciaMonotonia;

    private EstadoProcesamientoEnum estadoProcesamiento;
    private String motivoRechazo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fechaHoraRecepcion;
	
    @Schema(description = "IP desde la que se recibio la transmision. "
            + "La captura el servidor, no la envia la EPSM.",
            example = "192.168.100.240", accessMode = Schema.AccessMode.READ_ONLY)
    private String ipOrigen;

    @Schema(description = "Archivos adjuntos al registro, con la ruta para descargar cada uno")
    private List<AdjuntoDisponibleDTO> adjuntos;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaCreacion;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String usuarioCreacion;
}
