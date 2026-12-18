package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.base.EntidadAuditable;

/**
 * Permiso atomico sobre un recurso. El {@code codigo} es la autoridad que se evalua
 * en {@code @PreAuthorize("hasAuthority('usuarios:ver')")}, por eso la convencion
 * {@code recurso:accion} en minusculas.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "permiso")
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "id", callSuper = false)
public class Permiso extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, unique = true, length = 80)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    /** Agrupador para armar el menu del front: {@code usuarios}, {@code vehiculos}, etc. */
    @Column(name = "modulo", length = 50)
    private String modulo;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoEnum estado = EstadoEnum.ACTIVO;
}
