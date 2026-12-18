package py.gov.mitic.antsv.util;

import jakarta.servlet.http.HttpServletRequest;

/** Datos de la peticion que hacen falta para el log de auditoria. */
public final class HttpUtil {

    private static final String[] CABECERAS_PROXY = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP"
    };

    /**
     * IP del cliente. Detras del balanceador {@code getRemoteAddr()} devuelve la IP del
     * proxy, asi que se miran primero las cabeceras que este agrega.
     *
     * <p>Estas cabeceras las puede falsear el cliente si el borde no las sanea: sirve
     * para trazabilidad, no como control de acceso.</p>
     */
    public static String ipCliente(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        for (String cabecera : CABECERAS_PROXY) {
            String valor = request.getHeader(cabecera);
            if (valor != null && !valor.isBlank() && !"unknown".equalsIgnoreCase(valor)) {
                // X-Forwarded-For puede traer una cadena de IPs: la primera es el cliente
                int coma = valor.indexOf(',');
                return (coma > 0 ? valor.substring(0, coma) : valor).trim();
            }
        }
        return request.getRemoteAddr();
    }

    private HttpUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
