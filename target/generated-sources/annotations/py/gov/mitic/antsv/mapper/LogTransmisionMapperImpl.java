package py.gov.mitic.antsv.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.LogTransmisionResponseDTO;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T14:47:32-0300",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class LogTransmisionMapperImpl implements LogTransmisionMapper {

    @Override
    public LogTransmisionResponseDTO aDto(LogTransmisionPsicofisica entidad) {
        if ( entidad == null ) {
            return null;
        }

        LogTransmisionResponseDTO.LogTransmisionResponseDTOBuilder logTransmisionResponseDTO = LogTransmisionResponseDTO.builder();

        logTransmisionResponseDTO.id( entidad.getId() );
        logTransmisionResponseDTO.fechaHora( entidad.getFechaHora() );
        logTransmisionResponseDTO.codigoEpsm( entidad.getCodigoEpsm() );
        logTransmisionResponseDTO.codigoEquipoRnme( entidad.getCodigoEquipoRnme() );
        logTransmisionResponseDTO.codigoExamen( entidad.getCodigoExamen() );
        logTransmisionResponseDTO.usuario( entidad.getUsuario() );
        logTransmisionResponseDTO.ipOrigen( entidad.getIpOrigen() );
        logTransmisionResponseDTO.exito( entidad.getExito() );
        logTransmisionResponseDTO.estadoHttp( entidad.getEstadoHttp() );
        logTransmisionResponseDTO.codigoError( entidad.getCodigoError() );
        logTransmisionResponseDTO.mensaje( entidad.getMensaje() );
        logTransmisionResponseDTO.resultadoId( entidad.getResultadoId() );
        logTransmisionResponseDTO.hashPayload( entidad.getHashPayload() );
        logTransmisionResponseDTO.tamanioPayloadBytes( entidad.getTamanioPayloadBytes() );
        logTransmisionResponseDTO.duracionMs( entidad.getDuracionMs() );

        return logTransmisionResponseDTO.build();
    }

    @Override
    public List<LogTransmisionResponseDTO> aDtoLista(List<LogTransmisionPsicofisica> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<LogTransmisionResponseDTO> list = new ArrayList<LogTransmisionResponseDTO>( entidades.size() );
        for ( LogTransmisionPsicofisica logTransmisionPsicofisica : entidades ) {
            list.add( aDto( logTransmisionPsicofisica ) );
        }

        return list;
    }
}
