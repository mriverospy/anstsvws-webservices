package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.Dummy;

import java.util.List;
import java.util.Optional;

/**
 * PLANTILLA DE REPOSITORIO.
 * Query methods para lo simple; @Query para lo que no se expresa bien por nombre;
 * Specifications para filtros dinamicos.
 */
@Repository
public interface DummyRepository extends BaseRepository<Dummy, Long> {

    Optional<Dummy> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    List<Dummy> findByEstadoOrderByCodigoAsc(EstadoEnum estado);

    @Query("""
           SELECT d
             FROM Dummy d
            WHERE d.estado = :estado
              AND LOWER(d.descripcion) LIKE LOWER(CONCAT('%', :texto, '%'))
           """)
    List<Dummy> buscarPorDescripcion(@Param("estado") EstadoEnum estado,
                                     @Param("texto") String texto);

    @Query("SELECT COUNT(d) FROM Dummy d WHERE d.estado = :estado")
    long contarPorEstado(@Param("estado") EstadoEnum estado);
}
