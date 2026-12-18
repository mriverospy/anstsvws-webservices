package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.Usuario;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;


@Repository
public interface UsuarioRepository extends BaseRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByUsernameIgnoreCase(String username);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByUsername(String username);

    /**
     * Trae el usuario con roles y permisos en una sola consulta, para armar las
     * autoridades sin caer en N+1 ni en {@code LazyInitializationException}.
     * La comparacion es insensible a mayusculas.
     */
    @Query("""
           SELECT DISTINCT u
             FROM Usuario u
             LEFT JOIN FETCH u.roles r
             LEFT JOIN FETCH r.permisos
            WHERE LOWER(u.username) = LOWER(:username)
           """)
    Optional<Usuario> buscarConRolesYPermisos(@Param("username") String username);

    /**
     * Actualiza la marca de ultimo acceso sin cargar la entidad ni tocar la version
     * optimista, para que el login no compita con una edicion concurrente del usuario.
     */
    @Modifying
    @Query("UPDATE Usuario u SET u.fechaUltimoAcceso = :fecha WHERE u.id = :id")
    void registrarUltimoAcceso(@Param("id") Long id, @Param("fecha") LocalDateTime fecha);
	
	@Query("SELECT u.username FROM Usuario u WHERE u.codigoEpsm = :codigoEpsm")
	List<String> buscarUsernamesPorEpsm(@Param("codigoEpsm") String codigoEpsm);

}
