package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.Departamento;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartamentoRepository extends BaseRepository<Departamento, Integer> {

    List<Departamento> findByPaisIdPaisOrderByDescripcionAsc(Integer idPais);

    List<Departamento> findAllByOrderByDescripcionAsc();

    Optional<Departamento> findByCodigoDepartamento(String codigoDepartamento);

    boolean existsByCodigoDepartamento(String codigoDepartamento);

    /**
     * Solo los codigos, sin hidratar entidades: alimenta el cache que usa el
     * validador de recepcion.
     */
    @Query("""
           SELECT d.codigoDepartamento
             FROM Departamento d
            WHERE d.codigoDepartamento IS NOT NULL
           """)
    List<String> listarCodigos();
	
    /**
     * Codigo y nombre, sin hidratar entidades: alimenta el cache de nombres que usan
     * las consultas de resultados. Cada fila es {codigoDepartamento, descripcion}.
     */
    @Query("""
           SELECT d.codigoDepartamento, d.descripcion
             FROM Departamento d
            WHERE d.codigoDepartamento IS NOT NULL
           """)
    List<Object[]> listarNombres();
	
}
