package py.gov.mitic.antsv.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import py.gov.mitic.antsv.controller.ResultadoPsicofisicoController;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.common.ErrorResponse;
import py.gov.mitic.antsv.enums.CodigoErrorEnum;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;
import py.gov.mitic.antsv.security.UsuarioActual;
import py.gov.mitic.antsv.service.LogTransmisionService;
import py.gov.mitic.antsv.util.FechaUtil;
import py.gov.mitic.antsv.util.HttpUtil;

import java.util.List;

/**
 * RF.OT7.6 pide auditar <b>todo</b> intento de transmision. Los payloads que no pasan
 * Bean Validation o que llegan con JSON mal formado se rechazan antes de entrar al
 * service, asi que nunca llegarian al log si no se los atrapara aca.
 *
 * <p>Esta advice esta acotada al controller de transmision
 * ({@code assignableTypes}) y corre antes que {@code ManejadorGlobalExcepciones};
 * el resto de la aplicacion sigue usando el handler global.</p>
 */
@Slf4j
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = ResultadoPsicofisicoController.class)
public class ManejadorTransmisionPsicofisica {

    private final LogTransmisionService logTransmisionService;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {

        List<ErrorResponse.DetalleCampo> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(this::aDetalle)
                .toList();

        String resumen = detalles.stream()
                .map(d -> d.getCampo() + ": " + d.getMensaje())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Payload invalido");

        // El binding parcial deja lo que si se pudo mapear: alcanza para identificar la EPSM
        ResultadoPsicofisicoRequestDTO parcial =
                ex.getBindingResult().getTarget() instanceof ResultadoPsicofisicoRequestDTO dto ? dto : null;

        auditar(request, parcial, HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION, resumen);

        return construir(HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION,
                "Existen campos con errores de validacion", request, detalles);
    }

    /** JSON mal formado, enum desconocido, fecha con formato invalido. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonIlegible(HttpMessageNotReadableException ex,
                                                             HttpServletRequest request) {

        auditar(request, null, HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION,
                "Cuerpo de la peticion ilegible: " + ex.getMostSpecificCause().getMessage());

        return construir(HttpStatus.BAD_REQUEST, CodigoErrorEnum.VALIDACION,
                "El cuerpo de la peticion no se pudo interpretar. Verifique el formato del JSON, "
                        + "las fechas y los valores de los campos enumerados",
                request, null);
    }

    private void auditar(HttpServletRequest request,
                         ResultadoPsicofisicoRequestDTO parcial,
                         HttpStatus estado,
                         CodigoErrorEnum codigo,
                         String mensaje) {

        logTransmisionService.registrar(LogTransmisionPsicofisica.builder()
                .fechaHora(FechaUtil.ahora())
                .codigoEpsm(parcial == null ? null : parcial.getCodigoEpsm())
                .codigoEquipoRnme(parcial == null ? null : parcial.getCodigoEquipoRnme())
                .codigoExamen(parcial == null ? null : parcial.getCodigoExamen())
                .usuario(UsuarioActual.username().orElse(null))
                .ipOrigen(HttpUtil.ipCliente(request))
                .exito(false)
                .estadoHttp(estado.value())
                .codigoError(codigo.getCodigo())
                .mensaje(mensaje == null ? null : mensaje.substring(0, Math.min(mensaje.length(), 1000)))
                .build());
    }

    private ErrorResponse.DetalleCampo aDetalle(FieldError error) {
        return ErrorResponse.DetalleCampo.builder()
                .campo(error.getField())
                .mensaje(error.getDefaultMessage())
                // El valor rechazado se omite: en los adjuntos seria el Base64 completo
                .valorRechazado(esCampoVoluminoso(error.getField()) ? null : error.getRejectedValue())
                .build();
    }

    private boolean esCampoVoluminoso(String campo) {
        return campo != null && campo.contains("contenidoBase64");
    }

    private ResponseEntity<ErrorResponse> construir(HttpStatus status,
                                                    CodigoErrorEnum codigo,
                                                    String mensaje,
                                                    HttpServletRequest request,
                                                    List<ErrorResponse.DetalleCampo> detalles) {
        return ResponseEntity.status(status).body(ErrorResponse.builder()
                .estado(status.value())
                .error(status.getReasonPhrase())
                .codigo(codigo.getCodigo())
                .mensaje(mensaje)
                .ruta(request.getRequestURI())
                .detalles(detalles)
                .build());
    }
}
