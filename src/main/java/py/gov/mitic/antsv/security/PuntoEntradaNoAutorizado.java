package py.gov.mitic.antsv.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.common.ErrorResponse;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;

import java.io.IOException;

/**
 * Responde 401 en el formato de {@link ErrorResponse} cuando la peticion llega sin
 * token, con uno invalido o vencido.
 */
@Component
@RequiredArgsConstructor
public class PuntoEntradaNoAutorizado implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        ErrorResponse cuerpo = ErrorResponse.builder()
                .estado(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .codigo(CodigoErrorEnum.NO_AUTENTICADO.getCodigo())
                .mensaje("Debe autenticarse para acceder a este recurso")
                .ruta(request.getRequestURI())
                .build();

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
