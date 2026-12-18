package py.gov.mitic.antsv.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import py.gov.mitic.antsv.dto.LogTransmisionResponseDTO;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.WARN)
public interface LogTransmisionMapper {

    LogTransmisionResponseDTO aDto(LogTransmisionPsicofisica entidad);

    List<LogTransmisionResponseDTO> aDtoLista(List<LogTransmisionPsicofisica> entidades);
}
