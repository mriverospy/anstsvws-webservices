package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.Ciudad;

import java.util.List;
import java.util.Optional;

@Repository
public interface CiudadRepository extends BaseRepository<Ciudad, Integer> {

    List<Ciudad> findByDepartamentoIdDepartamentoOrderByDescripcionAsc(Integer idDepartamento);

    Optional<Ciudad> findByCodigoCiudadAndDepartamentoCodigoDepartamento(
            String codigoCiudad, String codigoDepartamento);

    /** Permite distinguir "el distrito no existe" de "existe en otro departamento". */
    boolean existsByCodigoCiudad(String codigoCiudad);

    @Query("""
           SELECT d.codigoDepartamento AS codigoDepartamento,
                  c.codigoDgeecIne     AS codigoDistrito
             FROM Ciudad c
             JOIN c.departamento d
            WHERE c.codigoDgeecIne IS NOT NULL
              AND d.codigoDepartamento IS NOT NULL
           """)
    List<ParUbicacion> listarParesValidos();
	
    /**
     * Codigo de departamento, codigo DGEEC del distrito y su nombre, sin hidratar
     * entidades. Cada fila es {codigoDepartamento, codigoDgeecIne, descripcion}.
     */
    @Query("""
           SELECT d.codigoDepartamento, c.codigoDgeecIne, c.descripcion
             FROM Ciudad c
             JOIN c.departamento d
            WHERE c.codigoDgeecIne IS NOT NULL
              AND d.codigoDepartamento IS NOT NULL
           """)
    List<Object[]> listarNombres();

    /** Proyeccion de solo lectura para {@link #listarParesValidos()}. */
    interface ParUbicacion {
        String getCodigoDepartamento();

        String getCodigoDistrito();
    }
}
