package py.gov.mitic.antsv.service;

import py.gov.mitic.antsv.dto.UbicacionValidable;

/**
 * Valida que los codigos geograficos de un payload existan en el catalogo.
 *
 * <p>Es el segundo nivel de validacion. El primero son las anotaciones de Bean
 * Validation del DTO, que resuelven obligatoriedad y formato sin tocar la base; aca
 * se resuelve <b>existencia</b> y <b>coherencia</b> (que el distrito pertenezca al
 * departamento declarado), que no se pueden expresar con anotaciones porque
 * requieren consultar el catalogo.</p>
 */
public interface UbicacionValidacionService {

    /**
     * Valida los cuatro codigos y aborta la recepcion si alguno no es valido.
     *
     * <p>Acumula todos los errores encontrados y los informa juntos en una sola
     * excepcion: si el equipo emisor mando mal el departamento y el distrito,
     * conviene que se entere de los dos de una vez y no de a uno por reintento.</p>
     *
     * @throws py.gov.mitic.antsv.exceptions.NegocioException si algun codigo no
     *         existe, si el distrito no pertenece al departamento declarado, si
     *         falta un codigo obligatorio o si el par opcional llego a medias.
     */
    void validar(UbicacionValidable datos);
}
