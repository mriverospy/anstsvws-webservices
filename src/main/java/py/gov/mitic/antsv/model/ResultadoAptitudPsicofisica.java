package py.gov.mitic.antsv.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.enums.EstadoProcesamientoEnum;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;
import py.gov.mitic.antsv.enums.SexoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;
import py.gov.mitic.antsv.model.base.EntidadAuditable;
import py.gov.mitic.antsv.enums.ResultadoTestEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de un examen de aptitud psicofisica transmitido por una EPSM (RF.OT7).
 *
 * <p>Cada campo marcado con "Dato N" corresponde al payload obligatorio de RF.OT7.2;
 * los marcados con "RF.OT7.3" son los metadatos del reporte que genera el equipo.</p>
 *
 * <p>Los codigos de EPSM, equipo, categoria y empresa se guardan como texto porque
 * esos catalogos todavia no existen en esta base (RNME). Cuando se incorporen, se
 * reemplazan por relaciones sin tocar el contrato del endpoint.</p>
 *
 * <p>Los de departamento y distrito si tienen catalogo ({@code Departamento} y
 * {@code Ciudad}) y {@code UbicacionValidacionService} verifica que existan antes
 * de persistir. Se siguen guardando como texto a proposito: el registro debe
 * conservar lo que transmitio el equipo aunque el catalogo cambie despues.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "resultado_aptitud_psicofisica", 
        uniqueConstraints = @UniqueConstraint(name = "uk_rap_equipo_examen",
                columnNames = {"codigo_equipo_rnme", "codigo_examen"}),
        indexes = {
                @Index(name = "ix_rap_epsm", columnList = "codigo_epsm"),
                @Index(name = "ix_rap_documento", columnList = "evaluado_nro_documento"),
                @Index(name = "ix_rap_fecha_examen", columnList = "fecha_hora_examen")
        })
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "id", callSuper = false)
public class ResultadoAptitudPsicofisica extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    /** RF.OT7.3: identificador del examen al que apunta el codigo QR. */
    @Column(name = "codigo_examen", nullable = false, length = 60)
    @ToString.Include
    private String codigoExamen;

    // ------------------------- EPSM y equipo -------------------------

    /** Dato 1. */
    @Column(name = "codigo_epsm", nullable = false, length = 30)
    @ToString.Include
    private String codigoEpsm;

    /** Dato 2. */
    @Column(name = "codigo_equipo_rnme", nullable = false, length = 30)
    private String codigoEquipoRnme;

    /** RF.OT7.3. */
    @Column(name = "numero_serie_equipo", nullable = false, length = 60)
    private String numeroSerieEquipo;

    /** Dato 3. */
    @Column(name = "resolucion_numero", nullable = false, length = 20)
    private String resolucionNumero;

    /** Dato 3. */
    @Column(name = "resolucion_anio", nullable = false)
    private Integer resolucionAnio;

    // ------------------------- Examen -------------------------

    /** Dato 4. */
    @Column(name = "fecha_hora_examen", nullable = false)
    private LocalDateTime fechaHoraExamen;

    // ------------------------- Evaluado -------------------------

    /** Dato 5. */
    @Enumerated(EnumType.STRING)
    @Column(name = "evaluado_tipo_documento", nullable = false, length = 10)
    private TipoDocumentoEnum evaluadoTipoDocumento;

    /** Dato 5. */
    @Column(name = "evaluado_nro_documento", nullable = false, length = 20)
    private String evaluadoNroDocumento;

    /** Dato 6. */
    @Column(name = "evaluado_nombre_completo", nullable = false, length = 200)
    private String evaluadoNombreCompleto;

    /** Dato 7. */
    @Enumerated(EnumType.STRING)
    @Column(name = "evaluado_sexo", nullable = false, length = 20)
    private SexoEnum evaluadoSexo;

    /** RF.OT7.3. */
    @Column(name = "evaluado_fecha_nacimiento")
    private LocalDate evaluadoFechaNacimiento;

    /** RF.OT7.3. */
    @Column(name = "evaluado_nacionalidad", length = 60)
    private String evaluadoNacionalidad;

    // ------------------------- Domicilio del evaluado -------------------------

    /** Dato 8: departamento del domicilio de la persona evaluada. Opcional. */
    @Column(name = "codigo_departamento", length = 10)
    private String codigoDepartamento;

    /** Dato 9: distrito del domicilio de la persona evaluada. Opcional. */
    @Column(name = "codigo_distrito", length = 10)
    private String codigoDistrito;

    // ------------------------- Ubicacion del equipo -------------------------

    /** RF.OT7.3: departamento donde opera el equipo psicofisico. */
    @Column(name = "codigo_departamento_equipo", nullable = false, length = 10)
    private String codigoDepartamentoEquipo;

    /** RF.OT7.3: distrito donde opera el equipo psicofisico. */
    @Column(name = "codigo_distrito_equipo", nullable = false, length = 10)
    private String codigoDistritoEquipo;

    // ------------------------- Resultado -------------------------

    /** Dato 10. */
    @Enumerated(EnumType.STRING)
    @Column(name = "resultado_final", nullable = false, length = 30)
    private ResultadoExamenEnum resultadoFinal;

    @Column(name = "restricciones", length = 300)
    private String restricciones;

    @Column(name = "observaciones", length = 1000)
    private String observaciones;

    /** Dato 11. */
    @Column(name = "codigo_categoria_licencia", nullable = false, length = 20)
    private String codigoCategoriaLicencia;

    // ------------------------- Empresa evaluadora -------------------------

    /** Dato 12. */
    @Column(name = "codigo_empresa_evaluadora", nullable = false, length = 30)
    private String codigoEmpresaEvaluadora;

    /** Dato 13. */
    @Column(name = "referencia_ubicacion_empresa", nullable = false, length = 300)
    private String referenciaUbicacionEmpresa;

    @Column(name = "latitud", precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 10, scale = 7)
    private BigDecimal longitud;

    // ------------------------- Evaluador y medico -------------------------

    /** Dato 14. */
    @Column(name = "evaluador_nro_documento", nullable = false, length = 20)
    private String evaluadorNroDocumento;

    /** Dato 15. */
    @Column(name = "evaluador_nombre_completo", nullable = false, length = 200)
    private String evaluadorNombreCompleto;

    /** RF.OT7.3. */
    @Column(name = "medico_nombre_completo", nullable = false, length = 200)
    private String medicoNombreCompleto;

    /** RF.OT7.3. */
    @Column(name = "medico_registro_profesional", nullable = false, length = 40)
    private String medicoRegistroProfesional;

    /** RF.OT7.3: destino del codigo QR. */
    @Column(name = "url_documento", length = 500)
    private String urlDocumento;
	
	// ------------------------- Resultados de la prueba ----------------------
	@Column(name = "test_bimotricidad", length = 20)
    private ResultadoTestEnum testBimotricidad;

    @Column(name = "test_audicion", length = 20, nullable = false)
    private ResultadoTestEnum testAudicion;

    @Column(name = "test_reaccion_simple", length = 20)
    private ResultadoTestEnum testReaccionSimple;

    @Column(name = "test_anticipacion", length = 20)
    private ResultadoTestEnum testAnticipacion;

    @Column(name = "test_vision", length = 20, nullable = false)
    private ResultadoTestEnum testVision;

    @Column(name = "test_punteo_lahy", length = 20)
    private ResultadoTestEnum testPunteoLahy;

    @Column(name = "test_reacciones_multiples", length = 20)
    private ResultadoTestEnum testReaccionesMultiples;

    @Column(name = "test_resistencia_monotonia", length = 20)
    private ResultadoTestEnum testResistenciaMonotonia;

    // ------------------------- Control de recepcion -------------------------

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_procesamiento", nullable = false, length = 30)
    private EstadoProcesamientoEnum estadoProcesamiento = EstadoProcesamientoEnum.RECIBIDO;

    @Column(name = "motivo_rechazo", length = 500)
    private String motivoRechazo;

    @Column(name = "fecha_hora_recepcion", nullable = false)
    private LocalDateTime fechaHoraRecepcion;

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;

    /** SHA-256 del payload recibido: sirve para probar que no se altero. */
    @Column(name = "hash_payload", length = 64)
    private String hashPayload;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoEnum estado = EstadoEnum.ACTIVO;

    @Builder.Default
    @OneToMany(mappedBy = "resultado", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DocumentoResultadoPsicofisico> documentos = new ArrayList<>();

    /** Mantiene los dos lados de la relacion en sincronia. */
    public void agregarDocumento(DocumentoResultadoPsicofisico documento) {
        documento.setResultado(this);
        this.documentos.add(documento);
    }
}
