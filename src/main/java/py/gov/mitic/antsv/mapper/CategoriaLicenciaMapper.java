package py.gov.mitic.antsv.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.model.CategoriaLicencia;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoriaLicenciaMapper {

    CategoriaLicenciaResponseDTO aDto(CategoriaLicencia entidad);

    List<CategoriaLicenciaResponseDTO> aDto(List<CategoriaLicencia> entidades);
}
