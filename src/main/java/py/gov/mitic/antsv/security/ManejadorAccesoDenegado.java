package py.gov.mitic.antsv.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.common.ErrorResponse;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;

import java.io.IOException;

/**
 * Responde 403 cuando el usuario esta autenticado pero le falta el rol o el permiso.
 *
 * <p>Sin este handler la cadena de filtros devuelve el 403 por defecto de Spring,
 * que no tiene el formato de {@link ErrorResponse}. El
 * {@code ManejadorGlobalExcepciones} solo alcanza a los {@code AccessDeniedException}
 * lanzados dentro de los controllers ({@code @PreAuthorize}), no a los de la cadena.</p>
 */
@Component
@RequiredArgsConstructor
public class ManejadorAccesoDenegado implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        ErrorResponse cuerpo = ErrorResponse.builder()
                .estado(HttpStatus.FORBIDDEN.value())
                .error(HttpStatus.FORBIDDEN.getReasonPhrase())
                .codigo(CodigoErrorEnum.SIN_PERMISO.getCodigo())
                .mensaje("No cuenta con permisos para realizar esta operacion")
                .ruta(request.getRequestURI())
                .build();

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
