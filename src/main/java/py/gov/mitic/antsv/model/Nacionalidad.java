package py.gov.mitic.antsv.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/** Nacionalidad aceptada en las transmisiones. Las bajas conservan el historico. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nacionalidad")
public class Nacionalidad implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nacionalidad")
    private Integer idNacionalidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pais", nullable = false)
    private Pais pais;

    @Column(name = "descripcion", nullable = false, length = 60, unique = true)
    private String descripcion;

    @Column(name = "activo", nullable = false)
    private Boolean activo;
}
