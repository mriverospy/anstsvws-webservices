package py.gov.mitic.antsv.repository;

import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.Pais;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaisRepository extends BaseRepository<Pais, Integer> {

    Optional<Pais> findByDescripcionIgnoreCase(String descripcion);

    List<Pais> findAllByOrderByDescripcionAsc();
}
