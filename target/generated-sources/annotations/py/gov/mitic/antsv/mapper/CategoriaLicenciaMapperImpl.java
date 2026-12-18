package py.gov.mitic.antsv.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.model.CategoriaLicencia;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T14:47:32-0300",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class CategoriaLicenciaMapperImpl implements CategoriaLicenciaMapper {

    @Override
    public CategoriaLicenciaResponseDTO aDto(CategoriaLicencia entidad) {
        if ( entidad == null ) {
            return null;
        }

        CategoriaLicenciaResponseDTO.CategoriaLicenciaResponseDTOBuilder categoriaLicenciaResponseDTO = CategoriaLicenciaResponseDTO.builder();

        categoriaLicenciaResponseDTO.codigo( entidad.getCodigo() );
        categoriaLicenciaResponseDTO.descripcion( entidad.getDescripcion() );

        return categoriaLicenciaResponseDTO.build();
    }

    @Override
    public List<CategoriaLicenciaResponseDTO> aDto(List<CategoriaLicencia> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<CategoriaLicenciaResponseDTO> list = new ArrayList<CategoriaLicenciaResponseDTO>( entidades.size() );
        for ( CategoriaLicencia categoriaLicencia : entidades ) {
            list.add( aDto( categoriaLicencia ) );
        }

        return list;
    }
}
