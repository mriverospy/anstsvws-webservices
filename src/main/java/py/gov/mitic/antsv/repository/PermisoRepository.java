package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.Permiso;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermisoRepository extends BaseRepository<Permiso, Long> {

    Optional<Permiso> findByCodigo(String codigo);

    List<Permiso> findByEstadoOrderByModuloAscCodigoAsc(EstadoEnum estado);

    @Query("""
           SELECT p
             FROM Rol r
             JOIN r.permisos p
            WHERE r.codigo = :codigoRol
              AND p.estado = :estado
            ORDER BY p.codigo
           """)
    List<Permiso> buscarPorRol(@Param("codigoRol") String codigoRol,
                               @Param("estado") EstadoEnum estado);
}
