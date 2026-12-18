package py.gov.mitic.antsv.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** Respuesta paginada independiente de la implementacion de Spring Data. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resultado paginado")
public class PageResponse<T> {

    private List<T> contenido;
    private int pagina;
    private int tamanio;
    private long totalElementos;
    private int totalPaginas;
    private boolean primera;
    private boolean ultima;

    public static <T> PageResponse<T> de(Page<T> page) {
        return PageResponse.<T>builder()
                .contenido(page.getContent())
                .pagina(page.getNumber())
                .tamanio(page.getSize())
                .totalElementos(page.getTotalElements())
                .totalPaginas(page.getTotalPages())
                .primera(page.isFirst())
                .ultima(page.isLast())
                .build();
    }

    public static <E, T> PageResponse<T> de(Page<E> page, Function<E, T> conversor) {
        return PageResponse.<T>builder()
                .contenido(page.getContent().stream().map(conversor).toList())
                .pagina(page.getNumber())
                .tamanio(page.getSize())
                .totalElementos(page.getTotalElements())
                .totalPaginas(page.getTotalPages())
                .primera(page.isFirst())
                .ultima(page.isLast())
                .build();
    }
}
