package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
 * Categoria de licencia de conducir (MOT, PAR, PRB, ...).
 *
 * <p>El {@code codigo} es lo que transmiten los equipos psicofisicos en el dato 11 y lo
 * que se guarda en {@code resultado_aptitud_psicofisica.codigo_categoria_licencia}.
 * Las categorias no se borran: se dan de baja con {@code activo = false}.</p>
 *
 * <p>La FK {@code fk_rap_categoria_licencia} (V9) apunta a {@code codigo}, no al id:
 * por eso {@code codigo} tiene el mismo largo que la columna de resultados y no se
 * debe modificar en una categoria que ya tenga resultados (la base lo rechaza).</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categoria_licencia",
        uniqueConstraints = @UniqueConstraint(name = "uk_categoria_licencia_codigo",
                columnNames = "codigo"))
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "idCategoriaLicencia")
public class CategoriaLicencia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria_licencia", nullable = false)
    @ToString.Include
    private Integer idCategoriaLicencia;

    @Column(name = "codigo", nullable = false, length = 20, updatable = false)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 100)
    @ToString.Include
    private String descripcion;

    /** {@code false}: ya no se acepta en transmisiones nuevas. */
    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = Boolean.TRUE;
}
