package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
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

import java.io.Serializable;

/**
 * Catalogo de ciudades. En la nomenclatura DGEEC/INE la ciudad es el
 * <b>distrito</b>: el {@code codigoDistrito} que transmite la EPSM se valida contra
 * {@code codigoCiudad}.
 *
 * <p>El indice unico es por {@code (id_departamento, codigo_ciudad)} porque el codigo
 * de distrito solo es unico dentro de su departamento. El indice simple sobre
 * {@code codigo_ciudad} sirve para el mensaje de error que distingue "no existe" de
 * "existe pero en otro departamento".</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ciudad",
        uniqueConstraints = @UniqueConstraint(name = "uk_ciudad_codigo",
                columnNames = {"id_departamento", "codigo_ciudad"}),
        indexes = {
                @Index(name = "ix_ciudad_departamento", columnList = "id_departamento"),
                @Index(name = "ix_ciudad_codigo", columnList = "codigo_ciudad")
        })
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "idCiudad")
public class Ciudad implements Serializable {

    @Id
    @Column(name = "id_ciudad", nullable = false)
    @ToString.Include
    private Integer idCiudad;

    @Column(name = "descripcion", nullable = false, length = 100)
    @ToString.Include
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_departamento", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ciudad_departamento"))
    private Departamento departamento;

    /** Codigo de distrito que transmiten los equipos psicofisicos. */
    @Column(name = "codigo_ciudad", length = 10)
    @ToString.Include
    private String codigoCiudad;

    /** Codigo del catalogo estadistico oficial (DGEEC / INE). */
    @Column(name = "codigo_dgeec_ine", length = 10)
    private String codigoDgeecIne;
}
