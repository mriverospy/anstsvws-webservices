package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoAptitudPsicofisicaRepository
        extends BaseRepository<ResultadoAptitudPsicofisica, Long> {

    /** Control de idempotencia antes de intentar el insert. */
    boolean existsByCodigoEquipoRnmeAndCodigoExamen(String codigoEquipoRnme, String codigoExamen);

    Optional<ResultadoAptitudPsicofisica> findByCodigoEquipoRnmeAndCodigoExamen(
            String codigoEquipoRnme, String codigoExamen);

    /** Historial de examenes de una persona, del mas reciente al mas viejo. */
    List<ResultadoAptitudPsicofisica> findByEvaluadoNroDocumentoOrderByFechaHoraExamenDesc(
            String evaluadoNroDocumento);

    @Query("""
           SELECT COUNT(r)
             FROM ResultadoAptitudPsicofisica r
            WHERE r.codigoEpsm = :codigoEpsm
              AND r.fechaHoraRecepcion >= CURRENT_DATE
           """)
    long contarTransmisionesDelDia(@Param("codigoEpsm") String codigoEpsm);
}
