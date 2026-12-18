package py.gov.mitic.antsv.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoRequestDTO;
import py.gov.mitic.antsv.dto.ResultadoPsicofisicoResponseDTO;
import py.gov.mitic.antsv.model.ResultadoAptitudPsicofisica;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-18T14:47:32-0300",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class ResultadoPsicofisicoMapperImpl implements ResultadoPsicofisicoMapper {

    @Override
    public ResultadoAptitudPsicofisica aEntidad(ResultadoPsicofisicoRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        ResultadoAptitudPsicofisica.ResultadoAptitudPsicofisicaBuilder resultadoAptitudPsicofisica = ResultadoAptitudPsicofisica.builder();

        resultadoAptitudPsicofisica.codigoExamen( dto.getCodigoExamen() );
        resultadoAptitudPsicofisica.codigoEpsm( dto.getCodigoEpsm() );
        resultadoAptitudPsicofisica.codigoEquipoRnme( dto.getCodigoEquipoRnme() );
        resultadoAptitudPsicofisica.numeroSerieEquipo( dto.getNumeroSerieEquipo() );
        resultadoAptitudPsicofisica.resolucionNumero( dto.getResolucionNumero() );
        resultadoAptitudPsicofisica.resolucionAnio( dto.getResolucionAnio() );
        resultadoAptitudPsicofisica.fechaHoraExamen( dto.getFechaHoraExamen() );
        resultadoAptitudPsicofisica.evaluadoTipoDocumento( dto.getEvaluadoTipoDocumento() );
        resultadoAptitudPsicofisica.evaluadoNroDocumento( dto.getEvaluadoNroDocumento() );
        resultadoAptitudPsicofisica.evaluadoNombreCompleto( dto.getEvaluadoNombreCompleto() );
        resultadoAptitudPsicofisica.evaluadoSexo( dto.getEvaluadoSexo() );
        resultadoAptitudPsicofisica.evaluadoFechaNacimiento( dto.getEvaluadoFechaNacimiento() );
        resultadoAptitudPsicofisica.evaluadoNacionalidad( dto.getEvaluadoNacionalidad() );
        resultadoAptitudPsicofisica.codigoDepartamento( dto.getCodigoDepartamento() );
        resultadoAptitudPsicofisica.codigoDistrito( dto.getCodigoDistrito() );
        resultadoAptitudPsicofisica.codigoDepartamentoEquipo( dto.getCodigoDepartamentoEquipo() );
        resultadoAptitudPsicofisica.codigoDistritoEquipo( dto.getCodigoDistritoEquipo() );
        resultadoAptitudPsicofisica.resultadoFinal( dto.getResultadoFinal() );
        resultadoAptitudPsicofisica.restricciones( dto.getRestricciones() );
        resultadoAptitudPsicofisica.observaciones( dto.getObservaciones() );
        resultadoAptitudPsicofisica.codigoCategoriaLicencia( dto.getCodigoCategoriaLicencia() );
        resultadoAptitudPsicofisica.codigoEmpresaEvaluadora( dto.getCodigoEmpresaEvaluadora() );
        resultadoAptitudPsicofisica.referenciaUbicacionEmpresa( dto.getReferenciaUbicacionEmpresa() );
        resultadoAptitudPsicofisica.latitud( dto.getLatitud() );
        resultadoAptitudPsicofisica.longitud( dto.getLongitud() );
        resultadoAptitudPsicofisica.evaluadorNroDocumento( dto.getEvaluadorNroDocumento() );
        resultadoAptitudPsicofisica.evaluadorNombreCompleto( dto.getEvaluadorNombreCompleto() );
        resultadoAptitudPsicofisica.medicoNombreCompleto( dto.getMedicoNombreCompleto() );
        resultadoAptitudPsicofisica.medicoRegistroProfesional( dto.getMedicoRegistroProfesional() );
        resultadoAptitudPsicofisica.urlDocumento( dto.getUrlDocumento() );
        resultadoAptitudPsicofisica.testBimotricidad( dto.getTestBimotricidad() );
        resultadoAptitudPsicofisica.testAudicion( dto.getTestAudicion() );
        resultadoAptitudPsicofisica.testReaccionSimple( dto.getTestReaccionSimple() );
        resultadoAptitudPsicofisica.testAnticipacion( dto.getTestAnticipacion() );
        resultadoAptitudPsicofisica.testVision( dto.getTestVision() );
        resultadoAptitudPsicofisica.testPunteoLahy( dto.getTestPunteoLahy() );
        resultadoAptitudPsicofisica.testReaccionesMultiples( dto.getTestReaccionesMultiples() );
        resultadoAptitudPsicofisica.testResistenciaMonotonia( dto.getTestResistenciaMonotonia() );

        return resultadoAptitudPsicofisica.build();
    }

    @Override
    public ResultadoPsicofisicoResponseDTO aDto(ResultadoAptitudPsicofisica entidad) {
        if ( entidad == null ) {
            return null;
        }

        ResultadoPsicofisicoResponseDTO.ResultadoPsicofisicoResponseDTOBuilder resultadoPsicofisicoResponseDTO = ResultadoPsicofisicoResponseDTO.builder();

        resultadoPsicofisicoResponseDTO.resultadoDescripcion( descripcionResultado( entidad.getResultadoFinal() ) );
        resultadoPsicofisicoResponseDTO.id( entidad.getId() );
        resultadoPsicofisicoResponseDTO.codigoExamen( entidad.getCodigoExamen() );
        resultadoPsicofisicoResponseDTO.codigoEpsm( entidad.getCodigoEpsm() );
        resultadoPsicofisicoResponseDTO.codigoEquipoRnme( entidad.getCodigoEquipoRnme() );
        resultadoPsicofisicoResponseDTO.numeroSerieEquipo( entidad.getNumeroSerieEquipo() );
        resultadoPsicofisicoResponseDTO.resolucionNumero( entidad.getResolucionNumero() );
        resultadoPsicofisicoResponseDTO.resolucionAnio( entidad.getResolucionAnio() );
        resultadoPsicofisicoResponseDTO.fechaHoraExamen( entidad.getFechaHoraExamen() );
        resultadoPsicofisicoResponseDTO.evaluadoTipoDocumento( entidad.getEvaluadoTipoDocumento() );
        resultadoPsicofisicoResponseDTO.evaluadoNroDocumento( entidad.getEvaluadoNroDocumento() );
        resultadoPsicofisicoResponseDTO.evaluadoNombreCompleto( entidad.getEvaluadoNombreCompleto() );
        resultadoPsicofisicoResponseDTO.evaluadoSexo( entidad.getEvaluadoSexo() );
        resultadoPsicofisicoResponseDTO.evaluadoFechaNacimiento( entidad.getEvaluadoFechaNacimiento() );
        resultadoPsicofisicoResponseDTO.evaluadoNacionalidad( entidad.getEvaluadoNacionalidad() );
        resultadoPsicofisicoResponseDTO.codigoDepartamento( entidad.getCodigoDepartamento() );
        resultadoPsicofisicoResponseDTO.codigoDistrito( entidad.getCodigoDistrito() );
        resultadoPsicofisicoResponseDTO.codigoDepartamentoEquipo( entidad.getCodigoDepartamentoEquipo() );
        resultadoPsicofisicoResponseDTO.codigoDistritoEquipo( entidad.getCodigoDistritoEquipo() );
        resultadoPsicofisicoResponseDTO.resultadoFinal( entidad.getResultadoFinal() );
        resultadoPsicofisicoResponseDTO.restricciones( entidad.getRestricciones() );
        resultadoPsicofisicoResponseDTO.observaciones( entidad.getObservaciones() );
        resultadoPsicofisicoResponseDTO.codigoCategoriaLicencia( entidad.getCodigoCategoriaLicencia() );
        resultadoPsicofisicoResponseDTO.codigoEmpresaEvaluadora( entidad.getCodigoEmpresaEvaluadora() );
        resultadoPsicofisicoResponseDTO.referenciaUbicacionEmpresa( entidad.getReferenciaUbicacionEmpresa() );
        resultadoPsicofisicoResponseDTO.latitud( entidad.getLatitud() );
        resultadoPsicofisicoResponseDTO.longitud( entidad.getLongitud() );
        resultadoPsicofisicoResponseDTO.evaluadorNroDocumento( entidad.getEvaluadorNroDocumento() );
        resultadoPsicofisicoResponseDTO.evaluadorNombreCompleto( entidad.getEvaluadorNombreCompleto() );
        resultadoPsicofisicoResponseDTO.medicoNombreCompleto( entidad.getMedicoNombreCompleto() );
        resultadoPsicofisicoResponseDTO.medicoRegistroProfesional( entidad.getMedicoRegistroProfesional() );
        resultadoPsicofisicoResponseDTO.urlDocumento( entidad.getUrlDocumento() );
        resultadoPsicofisicoResponseDTO.testVision( entidad.getTestVision() );
        resultadoPsicofisicoResponseDTO.testAudicion( entidad.getTestAudicion() );
        resultadoPsicofisicoResponseDTO.testBimotricidad( entidad.getTestBimotricidad() );
        resultadoPsicofisicoResponseDTO.testReaccionSimple( entidad.getTestReaccionSimple() );
        resultadoPsicofisicoResponseDTO.testReaccionesMultiples( entidad.getTestReaccionesMultiples() );
        resultadoPsicofisicoResponseDTO.testAnticipacion( entidad.getTestAnticipacion() );
        resultadoPsicofisicoResponseDTO.testPunteoLahy( entidad.getTestPunteoLahy() );
        resultadoPsicofisicoResponseDTO.testResistenciaMonotonia( entidad.getTestResistenciaMonotonia() );
        resultadoPsicofisicoResponseDTO.estadoProcesamiento( entidad.getEstadoProcesamiento() );
        resultadoPsicofisicoResponseDTO.motivoRechazo( entidad.getMotivoRechazo() );
        resultadoPsicofisicoResponseDTO.fechaHoraRecepcion( entidad.getFechaHoraRecepcion() );
        resultadoPsicofisicoResponseDTO.ipOrigen( entidad.getIpOrigen() );
        resultadoPsicofisicoResponseDTO.fechaCreacion( entidad.getFechaCreacion() );
        resultadoPsicofisicoResponseDTO.usuarioCreacion( entidad.getUsuarioCreacion() );

        return resultadoPsicofisicoResponseDTO.build();
    }

    @Override
    public List<ResultadoPsicofisicoResponseDTO> aDtoLista(List<ResultadoAptitudPsicofisica> entidades) {
        if ( entidades == null ) {
            return null;
        }

        List<ResultadoPsicofisicoResponseDTO> list = new ArrayList<ResultadoPsicofisicoResponseDTO>( entidades.size() );
        for ( ResultadoAptitudPsicofisica resultadoAptitudPsicofisica : entidades ) {
            list.add( aDto( resultadoAptitudPsicofisica ) );
        }

        return list;
    }
}
