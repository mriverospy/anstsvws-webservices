package py.gov.mitic.antsv.util;

/**
 * Normalizacion de los codigos de departamento y distrito.
 *
 * <p>Los codigos son numericos pero viajan y se guardan como texto, asi que
 * {@code "01"} y {@code "1"} son dos cadenas distintas que representan el mismo
 * departamento. Si el catalogo se carga con relleno de ceros y el equipo transmite
 * sin relleno (o al reves), la validacion rechazaria codigos perfectamente validos.
 *
 * <p>Por eso todo codigo pasa por aca antes de compararse: se recorta y se le quitan
 * los ceros a la izquierda, dejando siempre al menos un digito. La normalizacion se
 * aplica a los dos lados de la comparacion, el catalogo y el payload, y este es el
 * unico lugar del proyecto donde debe hacerse.</p>
 */
public final class CodigoUbicacionUtil {

    private CodigoUbicacionUtil() {
        throw new UnsupportedOperationException("Clase de utilidades");
    }

    /**
     * @return el codigo sin espacios ni ceros a la izquierda, o {@code null} si
     *         llego nulo o en blanco.
     */
    public static String normalizar(String codigo) {
        if (codigo == null) {
            return null;
        }
        String limpio = codigo.trim();
        if (limpio.isEmpty()) {
            return null;
        }

        int inicio = 0;
        while (inicio < limpio.length() - 1 && limpio.charAt(inicio) == '0') {
            inicio++;
        }
        return limpio.substring(inicio);
    }
}
