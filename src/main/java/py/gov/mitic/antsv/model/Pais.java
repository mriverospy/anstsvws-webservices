package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * Catalogo de paises.
 *
 * <p>El identificador es <b>asignado</b>, no autogenerado: los valores vienen del
 * catalogo oficial y se cargan por migracion, asi que el mismo id tiene que valer
 * igual en desarrollo, en homologacion y en produccion. Si en algun momento el alta
 * pasa a hacerse desde la aplicacion, hay que agregarle
 * {@code @GeneratedValue(strategy = GenerationType.IDENTITY)} y una secuencia.</p>
 *
 * <p>Tampoco extiende {@code EntidadAuditable}: es un catalogo estatico cargado por
 * script, donde las columnas de auditoria quedarian siempre en el usuario del
 * sistema. Si se habilita el ABM por pantalla, conviene hacerlo extender y agregar
 * esas cuatro columnas a la migracion.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pais")
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "idPais")
public class Pais implements Serializable {

    @Id
    @Column(name = "id_pais", nullable = false)
    @ToString.Include
    private Integer idPais;

    @Column(name = "descripcion", nullable = false, length = 100)
    @ToString.Include
    private String descripcion;

    /** Forma de nombrar a los habitantes: PARAGUAYA, ARGENTINA, BRASILENA. */
    @Column(name = "gentilicio", length = 100)
    private String gentilicio;
}
