package py.gov.mitic.antsv.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.dto.AdjuntoDisponibleDTO;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;
import py.gov.mitic.antsv.model.DocumentoResultadoPsicofisico;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoResultadoPsicofisicoRepository
        extends BaseRepository<DocumentoResultadoPsicofisico, Long> {

    Optional<DocumentoResultadoPsicofisico> findByResultadoIdAndTipo(
            Long resultadoId, TipoAdjuntoPsicofisicoEnum tipo);

    boolean existsByHashSha256(String hashSha256);

    /**
     * Metadatos de los adjuntos de varios registros en una sola consulta.
     *
     * <p>La proyeccion por constructor es lo que evita el problema de fondo: selecciona
     * columna por columna y nunca toca {@code contenido}, asi que un listado de 20
     * resultados con sus adjuntos no trae un solo byte de los PDF.</p>
     */
    @Query("""
           SELECT new py.gov.mitic.antsv.dto.AdjuntoDisponibleDTO(
                      d.resultado.id, d.tipo, d.nombreArchivo, d.tipoMime,
                      d.tamanioBytes, d.hashSha256, d.firmadoElectronicamente)
             FROM DocumentoResultadoPsicofisico d
            WHERE d.resultado.id IN :ids
            ORDER BY d.resultado.id, d.tipo
           """)
    List<AdjuntoDisponibleDTO> buscarMetadatos(@Param("ids") Collection<Long> ids);
}
