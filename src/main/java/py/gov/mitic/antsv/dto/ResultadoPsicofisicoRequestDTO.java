package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;
import py.gov.mitic.antsv.enums.SexoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;
import py.gov.mitic.antsv.enums.ResultadoTestEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Payload que transmite el equipo psicofisico de la EPSM (RF.OT7.1 y RF.OT7.2).
 *
 * <p>Este es el contrato publico del endpoint: cambiarle un nombre de campo rompe a
 * todos los equipos homologados, asi que cualquier modificacion va como version nueva
 * del recurso, no como edicion de esta clase.</p>
 *
 * <p>Los codigos de EPSM, equipo, departamento, distrito, categoria y empresa viajan
 * como texto. La validacion de formato esta aca; la de existencia contra los catalogos
 * (RNME, DGEEC) va en el service.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "ResultadoPsicofisicoRequestDTO",
        description = "Resultado de examen de aptitud psicofisica transmitido por una EPSM")
public class ResultadoPsicofisicoRequestDTO implements Serializable, UbicacionValidable {

    // ------------------------------------------------------------------
    // Identificacion del examen (RF.OT7.3)
    // ------------------------------------------------------------------

    @NotBlank(message = "El codigo del examen es obligatorio")
    @Size(max = 60, message = "El codigo del examen no puede superar los {max} caracteres")
    @Pattern(regexp = "^[A-Za-z0-9._:-]+$",
            message = "El codigo del examen solo admite letras, numeros, punto, guion, guion bajo y dos puntos")
    @Schema(description = "Identificador unico del examen al que apunta el codigo QR. "
            + "Es la clave de idempotencia: reenviar el mismo codigo desde el mismo equipo se rechaza como duplicado.",
            example = "EPSM001-2026-0000123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoExamen;

    // ------------------------------------------------------------------
    // Datos 1 a 3: EPSM, equipo y resolucion
    // ------------------------------------------------------------------

    @NotBlank(message = "El codigo de la EPSM es obligatorio")
    @Size(max = 30, message = "El codigo de la EPSM no puede superar los {max} caracteres")
    @Schema(description = "Dato 1. Codigo unico identificador de la EPSM. "
            + "Debe coincidir con la EPSM del usuario autenticado.",
            example = "EPSM-0012", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoEpsm;

    @NotBlank(message = "El codigo del equipo psicofisico es obligatorio")
    @Size(max = 30, message = "El codigo del equipo no puede superar los {max} caracteres")
    @Schema(description = "Dato 2. Codigo unico del equipo psicofisico en el RNME",
            example = "RNME-EQ-00345", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoEquipoRnme;

    @NotBlank(message = "El numero de serie del equipo es obligatorio")
    @Size(max = 60, message = "El numero de serie no puede superar los {max} caracteres")
    @Schema(description = "RF.OT7.3. Numero de serie del equipo que genero el reporte",
            example = "SN-PSF-2024-99871", requiredMode = Schema.RequiredMode.REQUIRED)
    private String numeroSerieEquipo;

    @NotBlank(message = "El numero de resolucion es obligatorio")
    @Size(max = 20, message = "El numero de resolucion no puede superar los {max} caracteres")
    @Schema(description = "Dato 3. Numero de la resolucion ANTSV de homologacion o renovacion",
            example = "1245", requiredMode = Schema.RequiredMode.REQUIRED)
    private String resolucionNumero;

    @NotNull(message = "El anio de la resolucion es obligatorio")
    @Min(value = 2000, message = "El anio de la resolucion no puede ser anterior a {value}")
    @Max(value = 2100, message = "El anio de la resolucion no puede ser posterior a {value}")
    @Schema(description = "Dato 3. Anio de la resolucion ANTSV",
            example = "2025", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer resolucionAnio;

    // ------------------------------------------------------------------
    // Dato 4: momento del examen
    // ------------------------------------------------------------------

    @NotNull(message = "La fecha y hora del examen es obligatoria")
    @PastOrPresent(message = "La fecha y hora del examen no puede ser futura")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Dato 4. Fecha y hora en que concluyo el examen, hora de Paraguay",
            example = "2026-09-10T14:35:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime fechaHoraExamen;

    // ------------------------------------------------------------------
    // Datos 5 a 7 y metadatos del evaluado (RF.OT7.3)
    // ------------------------------------------------------------------

    @NotNull(message = "El tipo de documento del evaluado es obligatorio")
    @Schema(description = "Dato 5. Tipo de documento del evaluado",
            example = "CI", requiredMode = Schema.RequiredMode.REQUIRED)
    private TipoDocumentoEnum evaluadoTipoDocumento;

    @NotBlank(message = "El numero de documento del evaluado es obligatorio")
    @Pattern(regexp = "^[A-Za-z0-9]{5,20}$",
            message = "El numero de documento del evaluado debe tener entre 5 y 20 caracteres alfanumericos")
    @Schema(description = "Dato 5. Numero de documento de identidad del evaluado, sin puntos ni guiones",
            example = "4567890", requiredMode = Schema.RequiredMode.REQUIRED)
    private String evaluadoNroDocumento;

    @NotBlank(message = "El nombre completo del evaluado es obligatorio")
    @Size(min = 3, max = 200, message = "El nombre del evaluado debe tener entre {min} y {max} caracteres")
    @Schema(description = "Dato 6. Nombre y apellido del evaluado",
            example = "Maria Fernanda Gonzalez Lopez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String evaluadoNombreCompleto;

    @NotNull(message = "El sexo del evaluado es obligatorio")
    @Schema(description = "Dato 7. Sexo del evaluado: M, F o X",
            example = "F", requiredMode = Schema.RequiredMode.REQUIRED)
    private SexoEnum evaluadoSexo;

    @NotNull(message = "La fecha de nacimiento del evaluado es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Schema(description = "RF.OT7.3. Fecha de nacimiento del evaluado", example = "1990-04-17", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate evaluadoFechaNacimiento;

    @NotBlank(message = "La nacionalidad del evaluado es obligatoria")
    @Size(max = 60, message = "La nacionalidad no puede superar los {max} caracteres")
    @Schema(description = "RF.OT7.3. Descripcion de una nacionalidad activa del catalogo GET /api/v1/ubicaciones/nacionalidades", example = "PARAGUAYA", requiredMode = Schema.RequiredMode.REQUIRED)
    private String evaluadoNacionalidad;

    // ------------------------------------------------------------------
    // Datos 8 y 9: domicilio de la persona evaluada
    // ------------------------------------------------------------------

    @NotBlank(message = "El codigo de departamento del evaluado es obligatorio")
    @Pattern(regexp = "^\\d{1,10}$", message = "El codigo de departamento debe ser numerico")
    @Schema(description = "Dato 8. Codigo del departamento del domicilio del evaluado",
            example = "11", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoDepartamento;

    @NotBlank(message = "El codigo de distrito del evaluado es obligatorio")
    @Pattern(regexp = "^\\d{1,10}$", message = "El codigo de distrito debe ser numerico")
    @Schema(description = "Dato 9. Codigo del distrito del domicilio del evaluado",
            example = "1101", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoDistrito;

    // ------------------------------------------------------------------
    // Ubicacion donde opera el equipo (RF.OT7.3)
    // ------------------------------------------------------------------

    @NotBlank(message = "El codigo de departamento donde opera el equipo es obligatorio")
    @Pattern(regexp = "^\\d{1,10}$", message = "El codigo de departamento del equipo debe ser numerico")
    @Schema(description = "RF.OT7.3. Codigo unico del departamento donde opera el equipo psicofisico",
            example = "11", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoDepartamentoEquipo;

    @NotBlank(message = "El codigo de distrito donde opera el equipo es obligatorio")
    @Pattern(regexp = "^\\d{1,10}$", message = "El codigo de distrito del equipo debe ser numerico")
    @Schema(description = "RF.OT7.3. Codigo unico del distrito donde opera el equipo psicofisico",
            example = "1101", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoDistritoEquipo;

    // ------------------------------------------------------------------
    // Datos 10 y 11: resultado
    // ------------------------------------------------------------------

    @NotNull(message = "El resultado final es obligatorio")
    @Schema(description = "Dato 10. Resultado final del examen",
            example = "APTO", requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"APTO", "APTO_CON_RESTRICCIONES", "NO_APTO"})
    private ResultadoExamenEnum resultadoFinal;

    @Size(max = 300, message = "Las restricciones no pueden superar los {max} caracteres")
    @Schema(description = "Restricciones aplicables. Obligatorio cuando el resultado es APTO_CON_RESTRICCIONES",
            example = "Uso obligatorio de lentes correctivos")
    private String restricciones;

    @Size(max = 1000, message = "Las observaciones no pueden superar los {max} caracteres")
    @Schema(description = "Observaciones del profesional")
    private String observaciones;

    // El formato se controla aca (400); la existencia en la tabla categoria_licencia,
    // en CategoriaLicenciaValidacionService (422). La lista de valores del @Schema es
    // solo documentacion: la que manda es la tabla.
    @NotBlank(message = "El codigo de categoria de licencia es obligatorio")
    @Size(max = 10, message = "El codigo de categoria no puede superar los {max} caracteres")
    @Schema(description = "Dato 11. Codigo de la categoria de licencia evaluada, segun el catalogo "
            + "GET /api/v1/categorias-licencia: MOT Motociclista, PAR Particular, PRB Profesional B, "
            + "PBS Profesional B Superior, PRA Profesional A, PAS Profesional A Superior, "
            + "PRC Profesional C, EXT Extranjero",
            example = "PAR", requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"MOT", "PAR", "PRB", "PBS", "PRA", "PAS", "PRC", "EXT"})
    private String codigoCategoriaLicencia;

    // ------------------------------------------------------------------
    // Datos 12 y 13: empresa que evalua
    // ------------------------------------------------------------------

    @NotBlank(message = "El codigo de la empresa evaluadora es obligatorio")
    @Size(max = 30, message = "El codigo de la empresa no puede superar los {max} caracteres")
    @Schema(description = "Dato 12. Codigo unico de la empresa que realiza la evaluacion",
            example = "EMP-00987", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigoEmpresaEvaluadora;

    @NotBlank(message = "La referencia de ubicacion de la empresa es obligatoria")
    @Size(max = 300, message = "La referencia de ubicacion no puede superar los {max} caracteres")
    @Schema(description = "Dato 13. Direccion o referencia de ubicacion de la empresa evaluadora",
            example = "Avda. Mariscal Lopez 1234 c/ Peru, Asuncion",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String referenciaUbicacionEmpresa;

    @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90")
    @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90")
    @Digits(integer = 3, fraction = 7, message = "La latitud admite hasta {fraction} decimales")
    @Schema(description = "Latitud de la empresa evaluadora, opcional", example = "-25.2967")
    private BigDecimal latitud;

    @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180")
    @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180")
    @Digits(integer = 3, fraction = 7, message = "La longitud admite hasta {fraction} decimales")
    @Schema(description = "Longitud de la empresa evaluadora, opcional", example = "-57.5759")
    private BigDecimal longitud;

    // ------------------------------------------------------------------
    // Datos 14 y 15: quien evalua
    // ------------------------------------------------------------------

    @NotBlank(message = "El numero de documento del evaluador es obligatorio")
    @Pattern(regexp = "^[A-Za-z0-9]{5,20}$",
            message = "El numero de documento del evaluador debe tener entre 5 y 20 caracteres alfanumericos")
    @Schema(description = "Dato 14. Numero de documento de quien realiza la evaluacion",
            example = "3214567", requiredMode = Schema.RequiredMode.REQUIRED)
    private String evaluadorNroDocumento;

    @NotBlank(message = "El nombre completo del evaluador es obligatorio")
    @Size(min = 3, max = 200, message = "El nombre del evaluador debe tener entre {min} y {max} caracteres")
    @Schema(description = "Dato 15. Nombre y apellido de quien realiza la evaluacion",
            example = "Carlos Alberto Benitez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String evaluadorNombreCompleto;

    // ------------------------------------------------------------------
    // Medico firmante (RF.OT7.3)
    // ------------------------------------------------------------------

    @NotBlank(message = "El nombre completo del medico es obligatorio")
    @Size(min = 3, max = 200, message = "El nombre del medico debe tener entre {min} y {max} caracteres")
    @Schema(description = "RF.OT7.3. Nombre completo del medico que firma el resultado",
            example = "Dra. Laura Beatriz Ramirez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String medicoNombreCompleto;

    @NotBlank(message = "El registro profesional del medico es obligatorio")
    @Size(max = 40, message = "El registro profesional no puede superar los {max} caracteres")
    @Schema(description = "RF.OT7.3. Numero de registro profesional del medico",
            example = "RP-12345", requiredMode = Schema.RequiredMode.REQUIRED)
    private String medicoRegistroProfesional;

    @NotBlank(message = "La URL del documento es obligatoria")
    @Size(max = 500, message = "La URL del documento no puede superar los {max} caracteres")
    @Pattern(regexp = "^$|^https://.+", message = "La URL del documento debe usar HTTPS")
    @Schema(description = "RF.OT7.3. Ubicacion en linea del documento firmado, destino del codigo QR",
            example = "https://epsm.example.py/examenes/EPSM001-2026-0000123.pdf", requiredMode = Schema.RequiredMode.REQUIRED)
    private String urlDocumento;

    // ------------------------------------------------------------------
    // Dato 16 y adjuntos del reporte
    // ------------------------------------------------------------------

    @Valid
    @NotNull(message = "El documento PDF del resultado es obligatorio")
    @Schema(description = "Dato 16. PDF del detalle del resultado firmado electronicamente por el medico",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private ArchivoAdjuntoDTO pdfResultado;

    @Valid
    @NotNull(message = "Fotografia del evaluado es obligatoria")
    @Schema(description = "RF.OT7.3. Fotografia del evaluado", requiredMode = Schema.RequiredMode.REQUIRED)
    private ArchivoAdjuntoDTO fotografiaEvaluado;

    @Valid
    @NotNull(message = "Firma del evaluado es obligatoria")
    @Schema(description = "RF.OT7.3. Firma del evaluado", requiredMode = Schema.RequiredMode.REQUIRED)
    private ArchivoAdjuntoDTO firmaEvaluado;

    @Valid
    @NotNull(message = "Firma del evaluador es obligatoria")
    @Schema(description = "RF.OT7.3. Firma del evaluador", requiredMode = Schema.RequiredMode.REQUIRED)
    private ArchivoAdjuntoDTO firmaEvaluador;
	
	// ------------------------------------------------------------------
    // Datos del resultado de la prueba
    // ------------------------------------------------------------------
	@NotNull(message = "El resultado del test de vision es obligatorio")
	@Schema(description = "Resultado del test de vision", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"},
			requiredMode = Schema.RequiredMode.REQUIRED)
	private ResultadoTestEnum testVision;
	
	@NotNull(message = "El resultado del test de audicion es obligatorio")
	@Schema(description = "Resultado del test de audicion", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"},
			requiredMode = Schema.RequiredMode.REQUIRED)
	private ResultadoTestEnum testAudicion;

	@Schema(description = "Resultado del test de bimotricidad", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testBimotricidad;

	@Schema(description = "Resultado del test de reaccion simple", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testReaccionSimple;
	
	@Schema(description = "Resultado del test de anticipacion", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testAnticipacion;
	
	@Schema(description = "Resultado del test de punteo de Lahy", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testPunteoLahy;
	
	@Schema(description = "Resultado del test de reacciones multiples", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testReaccionesMultiples;
	
	@Schema(description = "Resultado del test de resistencia a la monotonia", example = "Aprobado",
			allowableValues = {"Aprobado", "Rechazado"})
	private ResultadoTestEnum testResistenciaMonotonia;
	
}
