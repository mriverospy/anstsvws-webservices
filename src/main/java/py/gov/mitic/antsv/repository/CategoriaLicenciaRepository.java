package py.gov.mitic.antsv.repository;

import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.CategoriaLicencia;

import java.util.List;

@Repository
public interface CategoriaLicenciaRepository extends BaseRepository<CategoriaLicencia, Integer> {

    /** Categorias que se aceptan en las transmisiones, ordenadas para el combo. */
    List<CategoriaLicencia> findAllByActivoTrueOrderByCodigoAsc();
}
