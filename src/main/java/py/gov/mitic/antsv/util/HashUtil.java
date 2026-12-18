package py.gov.mitic.antsv.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Huellas SHA-256 para verificar integridad de payloads y adjuntos. */
public final class HashUtil {

    private static final String ALGORITMO = "SHA-256";

    public static String sha256Hex(byte[] datos) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            return HexFormat.of().formatHex(digest.digest(datos));
        } catch (NoSuchAlgorithmException ex) {
            // SHA-256 es obligatorio en toda JVM: si falta, el entorno esta roto.
            throw new IllegalStateException("Algoritmo " + ALGORITMO + " no disponible", ex);
        }
    }

    public static String sha256Hex(String texto) {
        return sha256Hex(texto.getBytes(StandardCharsets.UTF_8));
    }

    /** Comparacion en tiempo constante, para no filtrar informacion por el tiempo de respuesta. */
    public static boolean coincide(String hashEsperado, String hashCalculado) {
        if (hashEsperado == null || hashCalculado == null) {
            return false;
        }
        return MessageDigest.isEqual(
                hashEsperado.toLowerCase().getBytes(StandardCharsets.UTF_8),
                hashCalculado.toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    private HashUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
