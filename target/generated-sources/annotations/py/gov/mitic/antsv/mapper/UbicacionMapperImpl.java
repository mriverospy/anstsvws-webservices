package py.gov.mitic.antsv.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.CiudadResponseDTO;
import py.gov.mitic.antsv.dto.DepartamentoResponseDTO;
import py.gov.mitic.antsv.dto.PaisResponseDTO;
import py.gov.mitic.antsv.model.Ciudad;
import py.gov.mitic.antsv.model.Departamento;
import py.gov.mitic.antsv.model.Pais;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T14:47:32-0300",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class UbicacionMapperImpl implements UbicacionMapper {

    @Override
    public PaisResponseDTO aDto(Pais entidad) {
        if ( entidad == null ) {
            return null;
        }

        PaisResponseDTO.PaisResponseDTOBuilder paisResponseDTO = PaisResponseDTO.builder();

        paisResponseDTO.idPais( entidad.getIdPais() );
        paisResponseDTO.descripcion( entidad.getDescripcion() );
        paisResponseDTO.gentilicio( entidad.getGentilicio() );

        return paisResponseDTO.build();
    }

    @Override
    public List<PaisResponseDTO> aDtoPaises(List<Pais> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<PaisResponseDTO> list = new ArrayList<PaisResponseDTO>( entidades.size() );
        for ( Pais pais : entidades ) {
            list.add( aDto( pais ) );
        }

        return list;
    }

    @Override
    public DepartamentoResponseDTO aDto(Departamento entidad) {
        if ( entidad == null ) {
            return null;
        }

        DepartamentoResponseDTO.DepartamentoResponseDTOBuilder departamentoResponseDTO = DepartamentoResponseDTO.builder();

        departamentoResponseDTO.idPais( entidadPaisIdPais( entidad ) );
        departamentoResponseDTO.descripcionPais( entidadPaisDescripcion( entidad ) );
        departamentoResponseDTO.idDepartamento( entidad.getIdDepartamento() );
        departamentoResponseDTO.descripcion( entidad.getDescripcion() );
        departamentoResponseDTO.codigoDepartamento( entidad.getCodigoDepartamento() );
        departamentoResponseDTO.codigoDgeecIne( entidad.getCodigoDgeecIne() );

        return departamentoResponseDTO.build();
    }

    @Override
    public List<DepartamentoResponseDTO> aDtoDepartamentos(List<Departamento> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<DepartamentoResponseDTO> list = new ArrayList<DepartamentoResponseDTO>( entidades.size() );
        for ( Departamento departamento : entidades ) {
            list.add( aDto( departamento ) );
        }

        return list;
    }

    @Override
    public CiudadResponseDTO aDto(Ciudad entidad) {
        if ( entidad == null ) {
            return null;
        }

        CiudadResponseDTO.CiudadResponseDTOBuilder ciudadResponseDTO = CiudadResponseDTO.builder();

        ciudadResponseDTO.idDepartamento( entidadDepartamentoIdDepartamento( entidad ) );
        ciudadResponseDTO.descripcionDepartamento( entidadDepartamentoDescripcion( entidad ) );
        ciudadResponseDTO.idCiudad( entidad.getIdCiudad() );
        ciudadResponseDTO.descripcion( entidad.getDescripcion() );
        ciudadResponseDTO.codigoCiudad( entidad.getCodigoCiudad() );
        ciudadResponseDTO.codigoDgeecIne( entidad.getCodigoDgeecIne() );

        return ciudadResponseDTO.build();
    }

    @Override
    public List<CiudadResponseDTO> aDtoCiudades(List<Ciudad> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<CiudadResponseDTO> list = new ArrayList<CiudadResponseDTO>( entidades.size() );
        for ( Ciudad ciudad : entidades ) {
            list.add( aDto( ciudad ) );
        }

        return list;
    }

    private Integer entidadPaisIdPais(Departamento departamento) {
        Pais pais = departamento.getPais();
        if ( pais == null ) {
            return null;
        }
        return pais.getIdPais();
    }

    private String entidadPaisDescripcion(Departamento departamento) {
        Pais pais = departamento.getPais();
        if ( pais == null ) {
            return null;
        }
        return pais.getDescripcion();
    }

    private Integer entidadDepartamentoIdDepartamento(Ciudad ciudad) {
        Departamento departamento = ciudad.getDepartamento();
        if ( departamento == null ) {
            return null;
        }
        return departamento.getIdDepartamento();
    }

    private String entidadDepartamentoDescripcion(Ciudad ciudad) {
        Departamento departamento = ciudad.getDepartamento();
        if ( departamento == null ) {
            return null;
        }
        return departamento.getDescripcion();
    }
}
