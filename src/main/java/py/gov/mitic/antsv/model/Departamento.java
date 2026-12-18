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
 * Catalogo de departamentos. Identificador asignado, igual que {@link Pais}.
 *
 * <p>{@code codigoDepartamento} es el codigo que viaja en el payload de la EPSM
 * (Dato 8 y ubicacion del equipo). {@code codigoDgeecIne} es el codigo del catalogo
 * estadistico oficial, que se guarda aparte porque no siempre coincide con el que
 * usan los equipos homologados.</p>
 *
 * <p>El indice unico sobre {@code (id_pais, codigo_departamento)} no es decorativo:
 * el validador busca el departamento por codigo y necesita que esa busqueda devuelva
 * a lo sumo una fila.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "departamento",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_departamento_codigo",
                        columnNames = {"id_pais", "codigo_departamento"}),
                @UniqueConstraint(name = "uk_departamento_dgeec",
                        columnNames = {"id_pais", "codigo_dgeec_ine"})
        },
        indexes = @Index(name = "ix_departamento_pais", columnList = "id_pais"))
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "idDepartamento")
public class Departamento implements Serializable {

    @Id
    @Column(name = "id_departamento", nullable = false)
    @ToString.Include
    private Integer idDepartamento;

    @Column(name = "descripcion", nullable = false, length = 100)
    @ToString.Include
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pais", nullable = false,
            foreignKey = @ForeignKey(name = "fk_departamento_pais"))
    private Pais pais;

    /** Codigo que transmiten los equipos psicofisicos. */
    @Column(name = "codigo_departamento", length = 10)
    @ToString.Include
    private String codigoDepartamento;

    /** Codigo del catalogo estadistico oficial (DGEEC / INE). */
    @Column(name = "codigo_dgeec_ine", length = 10)
    private String codigoDgeecIne;
}
