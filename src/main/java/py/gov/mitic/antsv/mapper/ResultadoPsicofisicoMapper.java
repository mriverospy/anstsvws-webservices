package py.gov.mitic.antsv.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.enums.ResultadoExamenEnum;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;

import java.util.List;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ResultadoPsicofisicoMapper {

    /**
     * Payload -> entidad. Todo lo que decide el servidor (id, estado, recepcion,
     * auditoria, adjuntos) se ignora aca a proposito: no se acepta del cliente.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estadoProcesamiento", ignore = true)
    @Mapping(target = "motivoRechazo", ignore = true)
    @Mapping(target = "fechaHoraRecepcion", ignore = true)
    @Mapping(target = "ipOrigen", ignore = true)
    @Mapping(target = "hashPayload", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "documentos", ignore = true)
    // Los campos de EntidadAuditable no se listan: al ser heredados no forman parte del
    // builder que genera Lombok, y los completa JpaAuditingConfig al persistir.
    ResultadoAptitudPsicofisica aEntidad(ResultadoPsicofisicoRequestDTO dto);

    /**
     * Los adjuntos no se mapean desde {@code entidad.getDocumentos()}: esa coleccion
     * arrastra los BYTEA y en un listado provoca una consulta por fila. El service los
     * completa con una unica consulta de metadatos.
     *
     * <p>Los nombres de departamento y distrito tampoco salen de la entidad: el service
     * los resuelve contra el catalogo cacheado.</p>
     */
    @Mapping(target = "adjuntos", ignore = true)
    @Mapping(target = "nombreDepartamento", ignore = true)
    @Mapping(target = "nombreDistrito", ignore = true)
    @Mapping(target = "nombreDepartamentoEquipo", ignore = true)
    @Mapping(target = "nombreDistritoEquipo", ignore = true)
    @Mapping(target = "resultadoDescripcion", source = "resultadoFinal", qualifiedByName = "descripcionResultado")
    ResultadoPsicofisicoResponseDTO aDto(ResultadoAptitudPsicofisica entidad);

    List<ResultadoPsicofisicoResponseDTO> aDtoLista(List<ResultadoAptitudPsicofisica> entidades);

    @Named("descripcionResultado")
    default String descripcionResultado(ResultadoExamenEnum resultado) {
        return resultado == null ? null : resultado.getDescripcion();
    }
}
