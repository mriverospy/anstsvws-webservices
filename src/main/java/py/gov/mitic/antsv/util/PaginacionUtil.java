package py.gov.mitic.antsv.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginacionUtil {

    public static Pageable construir(Integer pagina, Integer tamanio, String campoOrden, String direccion) {
        int p = (pagina == null || pagina < 0) ? Constantes.PAGINA_DEFAULT : pagina;
        int t = (tamanio == null || tamanio <= 0) ? Constantes.TAMANIO_DEFAULT
                : Math.min(tamanio, Constantes.TAMANIO_MAXIMO);

        if (TextoUtil.estaVacio(campoOrden)) {
            return PageRequest.of(p, t);
        }

        Sort.Direction dir = Constantes.ORDEN_DESC.equalsIgnoreCase(direccion)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return PageRequest.of(p, t, Sort.by(dir, campoOrden));
    }

    private PaginacionUtil() {
        throw new UnsupportedOperationException("Clase utilitaria");
    }
}
