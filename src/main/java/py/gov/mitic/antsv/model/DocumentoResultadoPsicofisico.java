package py.gov.mitic.antsv.model;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;
import py.gov.mitic.antsv.model.base.EntidadAuditable;

/**
 * Adjunto binario de un resultado: el PDF firmado (Dato 16), la fotografia y las
 * firmas del reporte (RF.OT7.3).
 *
 * <p>Vive en tabla aparte para que los listados no arrastren los binarios. El
 * {@code contenido} es {@code LAZY}: solo se carga cuando alguien descarga.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "documento_resultado_psicofisico", 
        uniqueConstraints = @UniqueConstraint(name = "uk_drp_resultado_tipo",
                columnNames = {"resultado_id", "tipo"}))
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "id", callSuper = false)
public class DocumentoResultadoPsicofisico extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resultado_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_drp_resultado"))
    private ResultadoAptitudPsicofisica resultado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    @ToString.Include
    private TipoAdjuntoPsicofisicoEnum tipo;

    @Column(name = "nombre_archivo", nullable = false, length = 255)
    private String nombreArchivo;

    @Column(name = "tipo_mime", nullable = false, length = 100)
    private String tipoMime;

    @Column(name = "tamanio_bytes", nullable = false)
    private Long tamanioBytes;

    /** Huella del archivo: permite verificar que el binario no fue alterado. */
    @Column(name = "hash_sha256", nullable = false, length = 64)
    private String hashSha256;

    @Builder.Default
    @Column(name = "firmado_electronicamente", nullable = false)
    private Boolean firmadoElectronicamente = Boolean.FALSE;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "contenido", nullable = false)
    private byte[] contenido;
}
