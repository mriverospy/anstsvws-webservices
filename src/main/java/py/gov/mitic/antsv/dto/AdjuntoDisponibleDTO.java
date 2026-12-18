package py.gov.mitic.antsv.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import py.gov.mitic.antsv.enums.TipoAdjuntoPsicofisicoEnum;

import java.io.Serializable;

/**
 * Metadatos de un adjunto, sin el binario. Le dice al cliente que archivos tiene el
 * registro y con que URL bajarlos, sin obligarlo a intentar la descarga para saberlo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "AdjuntoDisponibleDTO", description = "Archivo adjunto al resultado")
public class AdjuntoDisponibleDTO implements Serializable {

    /**
     * Solo se usa para agrupar los adjuntos por registro cuando se resuelve un listado
     * en una sola consulta. No se serializa.
     */
    @JsonIgnore
    private Long resultadoId;

    @Schema(description = "Tipo de adjunto", example = "PDF_RESULTADO")
    private TipoAdjuntoPsicofisicoEnum tipo;

    @Schema(description = "Descripcion del tipo", example = "Detalle del resultado firmado electronicamente")
    private String tipoDescripcion;

    @Schema(description = "Nombre original del archivo", example = "resultado-0000123.pdf")
    private String nombreArchivo;

    @Schema(description = "Tipo MIME", example = "application/pdf")
    private String tipoMime;

    @Schema(description = "Tamanio en bytes", example = "248391")
    private Long tamanioBytes;

    @Schema(description = "SHA-256 del archivo almacenado")
    private String hashSha256;

    @Schema(description = "Indica si se le detecto una firma electronica embebida", example = "true")
    private Boolean firmadoElectronicamente;

    @Schema(description = "Ruta para descargar el archivo",
            example = "/api/v1/resultados-psicofisicos/84213/documento?tipo=PDF_RESULTADO")
    private String urlDescarga;

    /** Constructor usado por la consulta de metadatos del repositorio. */
    public AdjuntoDisponibleDTO(Long resultadoId,
                                TipoAdjuntoPsicofisicoEnum tipo,
                                String nombreArchivo,
                                String tipoMime,
                                Long tamanioBytes,
                                String hashSha256,
                                Boolean firmadoElectronicamente) {
        this.resultadoId = resultadoId;
        this.tipo = tipo;
        this.tipoDescripcion = tipo == null ? null : tipo.getDescripcion();
        this.nombreArchivo = nombreArchivo;
        this.tipoMime = tipoMime;
        this.tamanioBytes = tamanioBytes;
        this.hashSha256 = hashSha256;
        this.firmadoElectronicamente = firmadoElectronicamente;
        this.urlDescarga = tipo == null ? null : String.format(
                "/api/v1/resultados-psicofisicos/%d/documento?tipo=%s", resultadoId, tipo.name());
    }
}
