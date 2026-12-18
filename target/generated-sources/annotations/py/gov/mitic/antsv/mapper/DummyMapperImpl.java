package py.gov.mitic.antsv.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.DummyRequestDTO;
import py.gov.mitic.antsv.dto.DummyResponseDTO;
import py.gov.mitic.antsv.enums.EstadoEnum;
import py.gov.mitic.antsv.model.Dummy;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T14:47:32-0300",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class DummyMapperImpl implements DummyMapper {

    @Override
    public Dummy aEntidad(DummyRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Dummy dummy = new Dummy();

        dummy.setCodigo( dto.getCodigo() );
        dummy.setDescripcion( dto.getDescripcion() );
        dummy.setMonto( dto.getMonto() );
        dummy.setFechaVigencia( dto.getFechaVigencia() );
        dummy.setTipoDocumento( dto.getTipoDocumento() );

        dummy.setEstado( EstadoEnum.ACTIVO );

        return dummy;
    }

    @Override
    public DummyResponseDTO aDto(Dummy entidad) {
        if ( entidad == null ) {
            return null;
        }

        DummyResponseDTO dummyResponseDTO = new DummyResponseDTO();

        dummyResponseDTO.setEstadoDescripcion( descripcionEstado( entidad.getEstado() ) );
        dummyResponseDTO.setId( entidad.getId() );
        dummyResponseDTO.setCodigo( entidad.getCodigo() );
        dummyResponseDTO.setDescripcion( entidad.getDescripcion() );
        dummyResponseDTO.setMonto( entidad.getMonto() );
        dummyResponseDTO.setFechaVigencia( entidad.getFechaVigencia() );
        dummyResponseDTO.setTipoDocumento( entidad.getTipoDocumento() );
        dummyResponseDTO.setEstado( entidad.getEstado() );
        dummyResponseDTO.setFechaCreacion( entidad.getFechaCreacion() );
        dummyResponseDTO.setUsuarioCreacion( entidad.getUsuarioCreacion() );
        dummyResponseDTO.setFechaModificacion( entidad.getFechaModificacion() );
        dummyResponseDTO.setUsuarioModificacion( entidad.getUsuarioModificacion() );

        return dummyResponseDTO;
    }

    @Override
    public List<DummyResponseDTO> aDtoLista(List<Dummy> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<DummyResponseDTO> list = new ArrayList<DummyResponseDTO>( entidades.size() );
        for ( Dummy dummy : entidades ) {
            list.add( aDto( dummy ) );
        }

        return list;
    }

    @Override
    public void actualizar(DummyRequestDTO dto, Dummy entidad) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getDescripcion() != null ) {
            entidad.setDescripcion( dto.getDescripcion() );
        }
        if ( dto.getMonto() != null ) {
            entidad.setMonto( dto.getMonto() );
        }
        if ( dto.getFechaVigencia() != null ) {
            entidad.setFechaVigencia( dto.getFechaVigencia() );
        }
        if ( dto.getTipoDocumento() != null ) {
            entidad.setTipoDocumento( dto.getTipoDocumento() );
        }
    }
}
