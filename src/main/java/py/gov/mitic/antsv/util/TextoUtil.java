package py.gov.mitic.antsv.util;

import java.text.Normalizer;

public final class TextoUtil {

    public static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public static String limpiar(String valor) {
        return valor == null ? null : valor.trim().replaceAll("\\s{2,}", " ");
    }

    /** Quita tildes y pasa a mayusculas: util para busquedas insensibles. */
    public static String normalizar(String valor) {
        if (valor == null) {
            return null;
        }
        String sinTildes = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.toUpperCase().trim();
    }

    /** Envuelve el valor con comodines para clausulas LIKE. */
    public static String comodines(String valor) {
        return estaVacio(valor) ? null : "%" + valor.toLowerCase().trim() + "%";
    }

    /** Oculta parte de un documento o dato sensible: 1234567 -> ****567 */
    public static String enmascarar(String valor, int visibles) {
        if (estaVacio(valor) || valor.length() <= visibles) {
            return valor;
        }
        return "*".repeat(valor.length() - visibles) + valor.substring(valor.length() - visibles);
    }

    private TextoUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
