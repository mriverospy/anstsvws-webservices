package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Auditoria de cada intento de transmision, exitoso o fallido (RF.OT7.6).
 *
 * <p>Es append-only y no extiende {@code EntidadAuditable}: un log no se modifica,
 * y la fecha y el usuario ya son columnas propias.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "log_transmision_psicofisica", 
        indexes = {
                @Index(name = "ix_ltp_fecha", columnList = "fecha_hora"),
                @Index(name = "ix_ltp_epsm", columnList = "codigo_epsm,fecha_hora")
        })
@EqualsAndHashCode(of = "id")
public class LogTransmisionPsicofisica implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "codigo_epsm", length = 30)
    private String codigoEpsm;

    @Column(name = "codigo_equipo_rnme", length = 30)
    private String codigoEquipoRnme;

    @Column(name = "codigo_examen", length = 60)
    private String codigoExamen;

    /** Usuario de la EPSM que autentico la transmision. */
    @Column(name = "usuario", length = 60)
    private String usuario;

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;

    @Column(name = "exito", nullable = false)
    private Boolean exito;

    @Column(name = "estado_http", nullable = false)
    private Integer estadoHttp;

    /** Codigo interno del error, del catalogo {@code CodigoErrorEnum}. */
    @Column(name = "codigo_error", length = 20)
    private String codigoError;

    @Column(name = "mensaje", length = 1000)
    private String mensaje;

    /** Id del registro persistido, nulo cuando la transmision fue rechazada. */
    @Column(name = "resultado_id")
    private Long resultadoId;

    @Column(name = "hash_payload", length = 64)
    private String hashPayload;

    @Column(name = "tamanio_payload_bytes")
    private Long tamanioPayloadBytes;

    @Column(name = "duracion_ms")
    private Integer duracionMs;
}
