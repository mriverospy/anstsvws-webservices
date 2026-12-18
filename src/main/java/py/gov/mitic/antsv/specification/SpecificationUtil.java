package py.gov.mitic.antsv.specification;

import org.springframework.data.jpa.domain.Specification;
import py.gov.mitic.antsv.util.TextoUtil;

import java.time.LocalDate;

/**
 * Predicados reutilizables para armar Specifications.
 * Cuando el valor recibido es nulo el predicado devuelve {@code null} y Spring Data
 * lo descarta, por lo que el filtro simplemente no se aplica.
 */
public final class SpecificationUtil {

    public static <T> Specification<T> igual(String campo, Object valor) {
        return (root, query, cb) -> valor == null ? null : cb.equal(root.get(campo), valor);
    }

    public static <T> Specification<T> contiene(String campo, String texto) {
        return (root, query, cb) -> TextoUtil.estaVacio(texto)
                ? null
                : cb.like(cb.lower(root.get(campo)), TextoUtil.comodines(texto));
    }

    public static <T, Y extends Comparable<? super Y>> Specification<T> mayorOIgual(String campo, Y valor) {
        return (root, query, cb) -> valor == null
                ? null
                : cb.greaterThanOrEqualTo(root.<Y>get(campo), valor);
    }

    public static <T, Y extends Comparable<? super Y>> Specification<T> menorOIgual(String campo, Y valor) {
        return (root, query, cb) -> valor == null
                ? null
                : cb.lessThanOrEqualTo(root.<Y>get(campo), valor);
    }

    public static <T> Specification<T> entreFechas(String campo, LocalDate desde, LocalDate hasta) {
        return (root, query, cb) -> {
            if (desde != null && hasta != null) {
                return cb.between(root.<LocalDate>get(campo), desde, hasta);
            }
            if (desde != null) {
                return cb.greaterThanOrEqualTo(root.<LocalDate>get(campo), desde);
            }
            if (hasta != null) {
                return cb.lessThanOrEqualTo(root.<LocalDate>get(campo), hasta);
            }
            return null;
        };
    }

    private SpecificationUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
