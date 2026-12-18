package py.gov.mitic.antsv.specification;

import org.springframework.data.jpa.domain.Specification;
import py.gov.mitic.antsv.dto.LogTransmisionFiltroDTO;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;

import java.time.LocalDate;
import java.time.LocalTime;

/** Filtros del log de transmisiones (RF.OT7.6). */
public final class LogTransmisionSpecification {

    public static Specification<LogTransmisionPsicofisica> conFiltro(LogTransmisionFiltroDTO filtro) {
        return Specification
                .where(SpecificationUtil.<LogTransmisionPsicofisica>igual("codigoEpsm", filtro.getCodigoEpsm()))
                .and(SpecificationUtil.igual("codigoEquipoRnme", filtro.getCodigoEquipoRnme()))
                .and(SpecificationUtil.igual("exito", filtro.getExito()))
                .and(entreFechas(filtro.getFechaDesde(), filtro.getFechaHasta()));
    }

    public static Specification<LogTransmisionPsicofisica> entreFechas(LocalDate desde, LocalDate hasta) {
        return (root, query, cb) -> {
            if (desde == null && hasta == null) {
                return null;
            }
            if (desde != null && hasta != null) {
                return cb.between(root.get("fechaHora"), desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
            }
            return desde != null
                    ? cb.greaterThanOrEqualTo(root.get("fechaHora"), desde.atStartOfDay())
                    : cb.lessThanOrEqualTo(root.get("fechaHora"), hasta.atTime(LocalTime.MAX));
        };
    }

    private LogTransmisionSpecification() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
