package py.gov.mitic.antsv.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.base.EntidadAuditable;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuario")
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(of = "id", callSuper = false)
public class Usuario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 60)
    @ToString.Include
    private String username;

    /** Hash BCrypt. Nunca se expone en un DTO. */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 120)
    private String apellido;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "documento", length = 30)
    private String documento;

    /**
     * Codigo de la EPSM a la que pertenece el usuario. Solo lo tienen las cuentas de
     * servicio de las empresas habilitadas a transmitir; en los usuarios internos de la
     * ANTSV es nulo. Es lo que permite validar RF.OT7.4: que una EPSM no transmita en
     * nombre de otra.
     */
    @Column(name = "codigo_epsm", length = 30)
    private String codigoEpsm;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoEnum estado = EstadoEnum.ACTIVO;

    /** Se actualiza en cada login exitoso. */
    @Column(name = "fecha_ultimo_acceso")
    private LocalDateTime fechaUltimoAcceso;

    /**
     * LAZY: la unica ruta que los necesita es el login, y esa los trae con fetch join.
     */
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id"))
    private Set<Rol> roles = new HashSet<>();

    @Transient
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
