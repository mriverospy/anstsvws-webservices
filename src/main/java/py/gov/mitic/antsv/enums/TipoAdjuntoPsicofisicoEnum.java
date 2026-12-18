package py.gov.mitic.antsv.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Adjuntos que acompanian al registro (Dato 16 y RF.OT7.3). */
@Getter
@RequiredArgsConstructor
public enum TipoAdjuntoPsicofisicoEnum {

    PDF_RESULTADO("application/pdf", "Detalle del resultado firmado electronicamente"),
    FOTOGRAFIA_EVALUADO("image/jpeg", "Fotografia del evaluado"),
    FIRMA_EVALUADO("image/png", "Firma del evaluado"),
    FIRMA_EVALUADOR("image/png", "Firma del evaluador");

    private final String mimeEsperado;
    private final String descripcion;
}
