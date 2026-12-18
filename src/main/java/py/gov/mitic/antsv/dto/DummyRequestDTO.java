package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * PLANTILLA DE DTO DE ENTRADA.
 * <p>
 * Copiar esta clase, renombrarla y ajustar campos/validaciones.
 * Reglas del proyecto:
 * <ul>
 *   <li>El DTO de entrada NUNCA recibe el id en el body para creaciones (va en la URL).</li>
 *   <li>Toda validacion de formato vive aca; las de negocio, en el service.</li>
 *   <li>Los mensajes de validacion se escriben en espaniol, orientados al usuario final.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "DummyRequestDTO", description = "Plantilla de DTO de entrada")
public class DummyRequestDTO implements Serializable {

    // ---------- Texto obligatorio con longitud y patron ----------
    @NotBlank(message = "El codigo es obligatorio")
    @Size(min = 3, max = 30, message = "El codigo debe tener entre {min} y {max} caracteres")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "El codigo solo admite mayusculas, numeros, guion y guion bajo")
    @Schema(description = "Codigo unico del registro", example = "DUM-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String codigo;

    // ---------- Texto obligatorio simple ----------
    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 255, message = "La descripcion no puede superar los {max} caracteres")
    @Schema(description = "Descripcion del registro", example = "Registro de ejemplo")
    private String descripcion;

    // ---------- Numerico con rango ----------
    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.00", inclusive = true, message = "El monto no puede ser negativo")
    @Digits(integer = 13, fraction = 2, message = "El monto admite hasta {integer} enteros y {fraction} decimales")
    @Schema(description = "Monto asociado", example = "1500000.00")
    private BigDecimal monto;

    // ---------- Entero con rango ----------
    @Min(value = 1, message = "La cantidad minima es {value}")
    @Max(value = 9999, message = "La cantidad maxima es {value}")
    @Schema(description = "Cantidad", example = "10")
    private Integer cantidad;

    // ---------- Fecha ----------
    @NotNull(message = "La fecha de vigencia es obligatoria")
    @FutureOrPresent(message = "La fecha de vigencia no puede ser anterior a hoy")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Schema(description = "Fecha de vigencia", example = "2026-01-31", type = "string", format = "date")
    private LocalDate fechaVigencia;

    // ---------- Fecha y hora ----------
    @PastOrPresent(message = "La fecha de registro no puede ser futura")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Fecha y hora del evento", example = "2026-01-15T08:30:00")
    private LocalDateTime fechaEvento;

    // ---------- Enum ----------
    @NotNull(message = "El tipo de documento es obligatorio")
    @Schema(description = "Tipo de documento", example = "CI", implementation = TipoDocumentoEnum.class)
    private TipoDocumentoEnum tipoDocumento;

    // ---------- Email ----------
    @Email(message = "El correo electronico no tiene un formato valido")
    @Size(max = 150, message = "El correo no puede superar los {max} caracteres")
    @Schema(description = "Correo de contacto", example = "contacto@mitic.gov.py")
    private String email;

    // ---------- Booleano ----------
    @NotNull(message = "Debe indicar si el registro es vigente")
    @Schema(description = "Indica si el registro esta vigente", example = "true")
    private Boolean vigente;

    // ---------- Nombre JSON distinto al del atributo ----------
    @JsonProperty("nro_documento")
    @Pattern(regexp = "^\\d{5,15}$", message = "El numero de documento debe tener entre 5 y 15 digitos")
    @Schema(description = "Numero de documento", example = "1234567")
    private String numeroDocumento;

    // ---------- Solo escritura: se acepta en el request pero nunca se devuelve ----------
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 8, message = "La clave debe tener al menos {min} caracteres")
    @Schema(description = "Dato sensible que no se retorna nunca", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String clave;

    // ---------- Coleccion validada en cascada ----------
    @Valid
    @NotEmpty(message = "Debe informar al menos un detalle")
    @Size(max = 50, message = "No se admiten mas de {max} detalles")
    @Schema(description = "Lista de detalles asociados")
    private List<DetalleDummyDTO> detalles;

    // ---------- Referencia por id a otra entidad ----------
    @NotNull(message = "El identificador del padre es obligatorio")
    @Positive(message = "El identificador del padre debe ser positivo")
    @Schema(description = "Id de la entidad relacionada", example = "1")
    private Long padreId;

    /** Objeto anidado: se valida gracias a {@code @Valid} en el atributo contenedor. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "DetalleDummyDTO", description = "Detalle anidado de ejemplo")
    public static class DetalleDummyDTO implements Serializable {

        @NotBlank(message = "El item es obligatorio")
        @Size(max = 100)
        @Schema(description = "Nombre del item", example = "Item 1")
        private String item;

        @NotNull(message = "El valor es obligatorio")
        @DecimalMin(value = "0.01", message = "El valor debe ser mayor a cero")
        @Schema(description = "Valor del item", example = "150.50")
        private BigDecimal valor;
    }
}
