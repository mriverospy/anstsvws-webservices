package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.enums.NivelVerificacionFirmaEnum;

import java.time.LocalDateTime;

/**
 * Verificacion de la firma electronica embebida en un PDF.
 *
 * <p>No decide si la firma es obligatoria: eso lo resuelve quien llama. Si el PDF no
 * tiene firma devuelve {@link FirmaPdfInfo#sinFirma()}; si la tiene y no supera el
 * nivel configurado lanza {@code NegocioException} (HTTP 422). Una firma presente e
 * invalida se rechaza siempre, aunque la firma no sea obligatoria: un documento
 * adulterado es peor que uno sin firmar.</p>
 */
public interface FirmaPdfValidacionService {

    FirmaPdfInfo verificar(byte[] pdf);

    /**
     * Resultado de la verificacion. Los datos del firmante corresponden a la ultima
     * firma del documento y solo se completan desde el nivel {@code INTEGRIDAD}.
     *
     * @param firmado               {@code true} si tiene firma y supero el nivel configurado
     * @param nivelVerificado       nivel que se aplico; {@code null} si no tiene firma
     * @param cantidadFirmas        firmas encontradas (sin contar sellos de tiempo de documento)
     * @param firmante              CN del certificado
     * @param documentoFirmante     atributo SERIALNUMBER del certificado (en la PKI Paraguay, la cedula)
     * @param emisor                CN de la AC que emitio el certificado
     * @param serieCertificado      numero de serie del certificado, en hexadecimal
     * @param fechaFirmaDeclarada   fecha que declara el firmante; no es un sello de tiempo confiable
     */
    record FirmaPdfInfo(
            boolean firmado,
            NivelVerificacionFirmaEnum nivelVerificado,
            int cantidadFirmas,
            String firmante,
            String documentoFirmante,
            String emisor,
            String serieCertificado,
            LocalDateTime fechaFirmaDeclarada) {

        public static FirmaPdfInfo sinFirma() {
            return new FirmaPdfInfo(false, null, 0, null, null, null, null, null);
        }
    }
}
