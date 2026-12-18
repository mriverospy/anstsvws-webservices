package py.gov.mitic.antsv.util;

import java.time.ZoneId;

public final class Constantes {

    public static final ZoneId ZONA_PY = ZoneId.of("America/Asuncion");

    public static final String FORMATO_FECHA = "dd/MM/yyyy";
    public static final String FORMATO_FECHA_HORA = "dd/MM/yyyy HH:mm:ss";
    public static final String FORMATO_FECHA_ISO = "yyyy-MM-dd";

    public static final String HEADER_AUTORIZACION = "Authorization";
    public static final String PREFIJO_BEARER = "Bearer ";

    public static final int PAGINA_DEFAULT = 0;
    public static final int TAMANIO_DEFAULT = 20;
    public static final int TAMANIO_MAXIMO = 100;

    public static final String ORDEN_ASC = "ASC";
    public static final String ORDEN_DESC = "DESC";

    private Constantes() {
        throw new UnsupportedOperationException("Clase de constantes");
    }
}
