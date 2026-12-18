package py.gov.mitic.antsv.model;

import jakarta.persistence.*;
import lombok.*;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.enums.TipoDocumentoEnum;
import py.gov.mitic.antsv.model.base.EntidadAuditable;

import java.math.BigDecimal;
import java.time.LocalDate;


/**
 * PLANTILLA DE ENTIDAD JPA.
 * Copiar, renombrar y ajustar tabla/columnas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dummy",
        uniqueConstraints = @UniqueConstraint(name = "uk_dummy_codigo", columnNames = "codigo"),
        indexes = @Index(name = "ix_dummy_estado", columnList = "estado"))
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "id", callSuper = false)
public class Dummy extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ToString.Include
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    @Column(name = "monto", precision = 15, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_vigencia")
    private LocalDate fechaVigencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", length = 30)
    private TipoDocumentoEnum tipoDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoEnum estado = EstadoEnum.ACTIVO;

    /* Ejemplo de relacion (descomentar y adaptar):
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "padre_id", foreignKey = @ForeignKey(name = "fk_dummy_padre"))
    private Padre padre;

    @OneToMany(mappedBy = "dummy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DummyDetalle> detalles = new ArrayList<>();
    */
}
