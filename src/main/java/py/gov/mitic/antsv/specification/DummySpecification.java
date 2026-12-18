package py.gov.mitic.antsv.specification;

import org.springframework.data.jpa.domain.Specification;
import py.gov.mitic.antsv.dto.DummyFiltroDTO;
import py.gov.mitic.antsv.model.Dummy;
import py.gov.mitic.antsv.util.TextoUtil;

/**
 * PLANTILLA DE SPECIFICATION.
 * Cada filtro nulo aporta {@code null} y Spring lo descarta del WHERE.
 */
public final class DummySpecification {

    public static Specification<Dummy> conFiltro(DummyFiltroDTO filtro) {
        return Specification
                .where(SpecificationUtil.<Dummy>igual("codigo", filtro.getCodigo()))
                .and(SpecificationUtil.contiene("descripcion", filtro.getDescripcion()))
                .and(SpecificationUtil.igual("estado", filtro.getEstado()))
                .and(SpecificationUtil.entreFechas("fechaVigencia", filtro.getFechaDesde(), filtro.getFechaHasta()))
                .and(SpecificationUtil.mayorOIgual("monto", filtro.getMontoMinimo()))
                .and(SpecificationUtil.menorOIgual("monto", filtro.getMontoMaximo()))
                .and(busquedaLibre(filtro.getBusqueda()));
    }

    /** Ejemplo de predicado compuesto con OR. */
    public static Specification<Dummy> busquedaLibre(String texto) {
        return (root, query, cb) -> {
            if (TextoUtil.estaVacio(texto)) {
                return null;
            }
            String patron = TextoUtil.comodines(texto);
            return cb.or(
                    cb.like(cb.lower(root.get("codigo")), patron),
                    cb.like(cb.lower(root.get("descripcion")), patron));
        };
    }

    private DummySpecification() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
