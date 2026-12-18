package py.gov.mitic.antsv.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FechaUtil {

    private static final DateTimeFormatter FMT_FECHA =
            DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA);
    private static final DateTimeFormatter FMT_FECHA_HORA =
            DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA);

    public static LocalDateTime ahora() {
        return LocalDateTime.now(Constantes.ZONA_PY);
    }

    public static LocalDate hoy() {
        return LocalDate.now(Constantes.ZONA_PY);
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? null : fecha.format(FMT_FECHA);
    }

    public static String formatear(LocalDateTime fechaHora) {
        return fechaHora == null ? null : fechaHora.format(FMT_FECHA_HORA);
    }

    public static LocalDate parsear(String texto) {
        return (texto == null || texto.isBlank()) ? null : LocalDate.parse(texto, FMT_FECHA);
    }

    public static boolean estaVigente(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = hoy();
        return (desde == null || !hoy.isBefore(desde))
                && (hasta == null || !hoy.isAfter(hasta));
    }

    private FechaUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
