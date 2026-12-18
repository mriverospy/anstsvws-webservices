package py.gov.mitic.antsv.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import py.gov.mitic.antsv.dto.common.ErrorResponse;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(RecursoNoEncontradoException ex,
                                                             HttpServletRequest request) {
        log.warn("Recurso no encontrado: {}", ex.getMessage());
        return construir(HttpStatus.NOT_FOUND, ex.getCodigoError(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarDuplicado(RecursoDuplicadoException ex,
                                                          HttpServletRequest request) {
        log.warn("Recurso duplicado: {}", ex.getMessage());
        return construir(HttpStatus.CONFLICT, ex.getCodigoError(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErrorResponse> manejarNegocio(NegocioException ex,
                                                        HttpServletRequest request) {
        log.warn("Regla de negocio: {}", ex.getMessage());
        return construir(HttpStatus.UNPROCESSABLE_ENTITY, ex.getCodigoError(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(IntegracionException.class)
    public ResponseEntity<ErrorResponse> manejarIntegracion(IntegracionException ex,
                                                            HttpServletRequest request) {
        log.error("Error de integracion con {}: {}", ex.getServicio(), ex.getMessage(), ex);
        return construir(HttpStatus.BAD_GATEWAY, ex.getCodigoError(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        List<ErrorResponse.DetalleCampo> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(this::aDetalle)
                .toList();
        return construir(HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION,
                "Existen campos con errores de validacion", request, detalles);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> manejarTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                             HttpServletRequest request) {
        String mensaje = String.format("El parametro '%s' tiene un formato invalido", ex.getName());
        return construir(HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION, mensaje, request, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(AccessDeniedException ex,
                                                               HttpServletRequest request) {
        return construir(HttpStatus.FORBIDDEN, CodigoErrorEnum.SIN_PERMISO,
                "No cuenta con permisos para realizar esta operacion", request, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> manejarNoAutenticado(AuthenticationException ex,
                                                              HttpServletRequest request) {
        return construir(HttpStatus.UNAUTHORIZED, CodigoErrorEnum.NO_AUTENTICADO,
                "Credenciales invalidas o token expirado", request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarGenerico(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado", ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, CodigoErrorEnum.INTERNO,
                "Ocurrio un error inesperado. Contacte al administrador", request, null);
    }

    private ErrorResponse.DetalleCampo aDetalle(FieldError error) {
        return ErrorResponse.DetalleCampo.builder()
                .campo(error.getField())
                .mensaje(error.getDefaultMessage())
                .valorRechazado(error.getRejectedValue())
                .build();
    }

    private ResponseEntity<ErrorResponse> construir(HttpStatus status,
                                                    CodigoErrorEnum codigo,
                                                    String mensaje,
                                                    HttpServletRequest request,
                                                    List<ErrorResponse.DetalleCampo> detalles) {
        ErrorResponse body = ErrorResponse.builder()
                .estado(status.value())
                .error(status.getReasonPhrase())
                .codigo(codigo.getCodigo())
                .mensaje(mensaje)
                .ruta(request.getRequestURI())
                .detalles(detalles)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
