package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import py.gov.mitic.antsv.dto.UbicacionValidable;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.service.CatalogoUbicacionService;
import py.gov.mitic.antsv.service.CatalogoUbicacionService.CodigosUbicacion;
import py.gov.mitic.antsv.service.UbicacionValidacionService;
import py.gov.mitic.antsv.util.TextoUtil;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UbicacionValidacionServiceImpl implements UbicacionValidacionService {

    private static final String DOMICILIO = "domicilio del evaluado";
    private static final String EQUIPO = "ubicacion del equipo";

    private final CatalogoUbicacionService catalogoUbicacionService;

    @Override
    public void validar(UbicacionValidable datos) {
        if (datos == null) {
            throw new NegocioException("No se recibieron los datos de ubicacion");
        }

        CodigosUbicacion codigos = catalogoUbicacionService.codigosVigentes();

        // Con el catalogo vacio toda transmision fallaria con un mensaje que no
        // explica nada. Es un problema de operacion, no del emisor, y se dice asi.
        if (codigos.estaVacio()) {
            log.error("El catalogo de departamentos y distritos esta vacio: "
                    + "no se puede validar ninguna transmision");
            throw new NegocioException("El catalogo de departamentos y distritos no esta "
                    + "cargado en el servidor. Comuniquese con la ANTSV.");
        }

        List<String> errores = new ArrayList<>();

        validarPar(errores, codigos, DOMICILIO,
                datos.getCodigoDepartamento(), datos.getCodigoDistrito(),
                "codigoDepartamento", "codigoDistrito", false);

        validarPar(errores, codigos, EQUIPO,
                datos.getCodigoDepartamentoEquipo(), datos.getCodigoDistritoEquipo(),
                "codigoDepartamentoEquipo", "codigoDistritoEquipo", true);

        if (!errores.isEmpty()) {
            throw new NegocioException(String.join(" ", errores));
        }
    }

    /**
     * Valida un par departamento/distrito. El par es indivisible: o vienen los dos,
     * o no viene ninguno. Un distrito sin su departamento no se puede verificar,
     * porque el codigo de distrito solo es unico dentro del departamento.
     */
    private void validarPar(List<String> errores,
                            CodigosUbicacion codigos,
                            String contexto,
                            String codigoDepartamento,
                            String codigoDistrito,
                            String campoDepartamento,
                            String campoDistrito,
                            boolean obligatorio) {

        boolean hayDepartamento = !TextoUtil.estaVacio(codigoDepartamento);
        boolean hayDistrito = !TextoUtil.estaVacio(codigoDistrito);

        if (!hayDepartamento && !hayDistrito) {
            if (obligatorio) {
                errores.add(String.format(
                        "Los codigos de departamento y distrito de la %s son obligatorios (%s, %s).",
                        contexto, campoDepartamento, campoDistrito));
            }
            return;
        }

        if (!hayDepartamento || !hayDistrito) {
            errores.add(String.format(
                    "Para la %s debe enviar el departamento y el distrito juntos: "
                            + "falta %s.",
                    contexto, hayDepartamento ? campoDistrito : campoDepartamento));
            return;
        }

        boolean departamentoValido = codigos.departamentoValido(codigoDepartamento);
        if (!departamentoValido) {
            errores.add(String.format(
                    "El codigo de departamento '%s' de la %s no existe en el catalogo (%s).",
                    codigoDepartamento, contexto, campoDepartamento));
        }

        if (codigos.distritoPerteneceA(codigoDistrito, codigoDepartamento)) {
            return;
        }

        if (!codigos.distritoExiste(codigoDistrito)) {
            errores.add(String.format(
                    "El codigo de distrito '%s' de la %s no existe en el catalogo (%s).",
                    codigoDistrito, contexto, campoDistrito));
        } else if (departamentoValido) {
            // El distrito existe y el departamento tambien, pero no se corresponden.
            // Si el departamento ya fallo, este mensaje solo agregaria ruido.
            errores.add(String.format(
                    "El distrito '%s' de la %s no pertenece al departamento '%s' (%s).",
                    codigoDistrito, contexto, codigoDepartamento, campoDistrito));
        }
    }
}
