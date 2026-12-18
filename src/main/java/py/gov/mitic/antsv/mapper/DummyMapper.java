package py.gov.mitic.antsv.mapper;

import org.mapstruct.*;
import py.gov.mitic.antsv.dto.DummyRequestDTO;
import py.gov.mitic.antsv.dto.DummyResponseDTO;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.Dummy;
import py.gov.mitic.antsv.util.TextoUtil;

import java.util.List;


/**
 * PLANTILLA DE MAPPER (MapStruct).
 * El {@code componentModel} viene por compilerArg del pom, no hace falta declararlo.
 */
@Mapper(
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        builder = @Builder(disableBuilder = true)
)
public interface DummyMapper {

    // ---------- DTO -> Entidad (alta) ----------
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", constant = "ACTIVO")
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    @Mapping(target = "fechaModificacion", ignore = true)
    @Mapping(target = "usuarioModificacion", ignore = true)
    @Mapping(target = "version", ignore = true)
    Dummy aEntidad(DummyRequestDTO dto);

    // ---------- Entidad -> DTO ----------
    @Mapping(target = "estadoDescripcion", source = "estado", qualifiedByName = "descripcionEstado")
    @Mapping(target = "numeroDocumento", ignore = true)
    @Mapping(target = "detalles", ignore = true)
    DummyResponseDTO aDto(Dummy entidad);

    List<DummyResponseDTO> aDtoLista(List<Dummy> entidades);

    // ---------- Actualizacion parcial sobre una entidad ya cargada ----------
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codigo", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    @Mapping(target = "version", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void actualizar(DummyRequestDTO dto, @MappingTarget Dummy entidad);

    // ---------- Conversiones personalizadas ----------
    @Named("descripcionEstado")
    default String descripcionEstado(EstadoEnum estado) {
        return estado == null ? null : estado.getDescripcion();
    }

    @Named("enmascararDocumento")
    default String enmascararDocumento(String documento) {
        return TextoUtil.enmascarar(documento, 3);
    }
}
