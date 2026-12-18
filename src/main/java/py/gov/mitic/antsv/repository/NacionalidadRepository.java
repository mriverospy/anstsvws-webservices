package py.gov.mitic.antsv.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import py.gov.mitic.antsv.model.Nacionalidad;

import java.util.List;
import java.util.Optional;

@Repository
public interface NacionalidadRepository extends BaseRepository<Nacionalidad, Integer> {
    Optional<Nacionalidad> findByDescripcionIgnoreCaseAndActivoTrue(String descripcion);
    @EntityGraph(attributePaths = "pais")
    List<Nacionalidad> findAllByActivoTrueOrderByDescripcionAsc();
}
