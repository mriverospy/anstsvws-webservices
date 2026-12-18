package py.gov.mitic.antsv.enums;

/**
 * Hasta donde se verifica la firma electronica del PDF del resultado.
 *
 * <p>Cada nivel incluye a los anteriores. Se configura con
 * {@code antsv.firma-digital.nivel}; si hay que exigir o no que el PDF venga firmado
 * lo sigue decidiendo {@code exigirPdfFirmado} de {@code PsicofisicoProperties}.</p>
 */
public enum NivelVerificacionFirmaEnum {

    /** Solo que el PDF tenga una firma embebida. No verifica nada de ella. */
    PRESENCIA("Firma embebida presente"),

    /** Ademas, que la firma sea criptograficamente valida y cubra el documento completo. */
    INTEGRIDAD("Firma integra"),

    /**
     * Ademas, que el certificado del firmante este vigente, sirva para firmar y
     * encadene a una AC del almacen de confianza.
     */
    CONFIANZA("Firma integra con certificado de confianza");

    private final String descripcion;

    NivelVerificacionFirmaEnum(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** {@code true} si este nivel exige al menos lo que exige {@code otro}. */
    public boolean incluye(NivelVerificacionFirmaEnum otro) {
        return compareTo(otro) >= 0;
    }
}
