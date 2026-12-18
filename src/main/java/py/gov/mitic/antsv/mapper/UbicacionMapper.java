package py.gov.mitic.antsv.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import py.gov.mitic.antsv.dto.CiudadResponseDTO;
import py.gov.mitic.antsv.dto.DepartamentoResponseDTO;
import py.gov.mitic.antsv.dto.PaisResponseDTO;
import py.gov.mitic.antsv.dto.NacionalidadResponseDTO;
import py.gov.mitic.antsv.model.Ciudad;
import py.gov.mitic.antsv.model.Departamento;
import py.gov.mitic.antsv.model.Pais;
import py.gov.mitic.antsv.model.Nacionalidad;

import java.util.List;

/**
 * Un solo mapper para las tres entidades del catalogo: son de lectura y comparten
 * el mismo ciclo de vida, no tiene sentido partirlo en tres.
 *
 * <p>Los metodos de lista llevan nombres distintos a proposito: con tres sobrecargas
 * de {@code aDto} sobre {@code List<?>} MapStruct no puede resolver cual aplicar.</p>
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UbicacionMapper {

    PaisResponseDTO aDto(Pais entidad);

    List<PaisResponseDTO> aDtoPaises(List<Pais> entidades);

    @Mapping(source = "pais.idPais", target = "idPais")
    @Mapping(source = "pais.descripcion", target = "descripcionPais")
    NacionalidadResponseDTO aDto(Nacionalidad entidad);

    List<NacionalidadResponseDTO> aDtoNacionalidades(List<Nacionalidad> entidades);

    @Mapping(source = "pais.idPais", target = "idPais")
    @Mapping(source = "pais.descripcion", target = "descripcionPais")
    DepartamentoResponseDTO aDto(Departamento entidad);

    List<DepartamentoResponseDTO> aDtoDepartamentos(List<Departamento> entidades);

    @Mapping(source = "departamento.idDepartamento", target = "idDepartamento")
    @Mapping(source = "departamento.descripcion", target = "descripcionDepartamento")
    CiudadResponseDTO aDto(Ciudad entidad);

    List<CiudadResponseDTO> aDtoCiudades(List<Ciudad> entidades);
}
