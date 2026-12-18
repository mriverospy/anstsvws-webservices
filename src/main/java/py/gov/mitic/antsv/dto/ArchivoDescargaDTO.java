package py.gov.mitic.antsv.dto;

/**
 * Adjunto listo para escribirse en la respuesta HTTP.
 *
 * @param nombreArchivo nombre con el que se ofrece la descarga
 * @param tipoMime      content type a devolver
 * @param hashSha256    huella almacenada, se expone en una cabecera para conciliacion
 * @param contenido     bytes del archivo
 */
public record ArchivoDescargaDTO(
        String nombreArchivo,
        String tipoMime,
        String hashSha256,
        byte[] contenido
) {
}
