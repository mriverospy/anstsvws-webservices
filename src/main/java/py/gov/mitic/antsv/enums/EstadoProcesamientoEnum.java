package py.gov.mitic.antsv.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Estado del registro dentro de la ANTSV, informado en la confirmacion de
 * recepcion (RF.OT7.5).
 */
@Getter
@RequiredArgsConstructor
public enum EstadoProcesamientoEnum {

    /** Llego y se persistio, pendiente de validaciones diferidas. */
    RECIBIDO("RECIBIDO", "Recibido"),
    /** Paso todas las validaciones de contenido. */
    VALIDADO("VALIDADO", "Validado"),
    /** Se descarto por una inconsistencia detectada despues de la recepcion. */
    RECHAZADO("RECHAZADO", "Rechazado"),
    /** Ya fue consumido por el proceso que actualiza el legajo del conductor. */
    PROCESADO("PROCESADO", "Procesado");

    private final String codigo;
    private final String descripcion;
}
