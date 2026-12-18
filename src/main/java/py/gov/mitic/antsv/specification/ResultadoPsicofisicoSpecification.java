package py.gov.mitic.antsv.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoFiltroDTO;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;
import py.gov.mitic.antsv.util.TextoUtil;

import java.time.LocalDate;
import java.time.LocalTime;

/** Filtros dinamicos sobre los resultados psicofisicos. */
public final class ResultadoPsicofisicoSpecification {

    public static Specification<ResultadoAptitudPsicofisica> conFiltro(ResultadoPsicofisicoFiltroDTO filtro) {
        return Specification
                .where(SpecificationUtil.<ResultadoAptitudPsicofisica>igual("codigoEpsm", filtro.getCodigoEpsm()))
                .and(SpecificationUtil.igual("codigoEquipoRnme", filtro.getCodigoEquipoRnme()))
                .and(SpecificationUtil.igual("codigoExamen", filtro.getCodigoExamen()))
                .and(SpecificationUtil.igual("evaluadoNroDocumento", filtro.getEvaluadoNroDocumento()))
                .and(SpecificationUtil.contiene("evaluadoNombreCompleto", filtro.getEvaluadoNombre()))
                .and(SpecificationUtil.igual("resultadoFinal", filtro.getResultadoFinal()))
                .and(SpecificationUtil.igual("estadoProcesamiento", filtro.getEstadoProcesamiento()))
                .and(SpecificationUtil.igual("codigoDepartamento", filtro.getCodigoDepartamento()))
                .and(SpecificationUtil.igual("codigoDistrito", filtro.getCodigoDistrito()))
                .and(SpecificationUtil.igual("codigoDepartamentoEquipo", filtro.getCodigoDepartamentoEquipo()))
                .and(SpecificationUtil.igual("codigoDistritoEquipo", filtro.getCodigoDistritoEquipo()))
                .and(SpecificationUtil.igual("codigoCategoriaLicencia", filtro.getCodigoCategoriaLicencia()))
                .and(entreFechasDeExamen(filtro.getFechaDesde(), filtro.getFechaHasta()));
    }

    /**
     * El campo es {@code TIMESTAMP} y el filtro son fechas: el limite superior se lleva
     * al final del dia para que un examen de las 18:00 entre en el rango.
     */
    public static Specification<ResultadoAptitudPsicofisica> entreFechasDeExamen(LocalDate desde, LocalDate hasta) {
        return (root, query, cb) -> {
            if (desde == null && hasta == null) {
                return null;
            }
            if (desde != null && hasta != null) {
                return cb.between(root.get("fechaHoraExamen"),
                        desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
            }
            return desde != null
                    ? cb.greaterThanOrEqualTo(root.get("fechaHoraExamen"), desde.atStartOfDay())
                    : cb.lessThanOrEqualTo(root.get("fechaHoraExamen"), hasta.atTime(LocalTime.MAX));
        };
    }

    /** Busqueda libre sobre documento y nombre del evaluado. */
    public static Specification<ResultadoAptitudPsicofisica> busquedaLibre(String texto) {
        return (root, query, cb) -> {
            if (TextoUtil.estaVacio(texto)) {
                return null;
            }
            String patron = TextoUtil.comodines(texto);
            Predicate porNombre = cb.like(cb.lower(root.get("evaluadoNombreCompleto")), patron);
            Predicate porDocumento = cb.like(cb.lower(root.get("evaluadoNroDocumento")), patron);
            return cb.or(porNombre, porDocumento);
        };
    }

    private ResultadoPsicofisicoSpecification() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
