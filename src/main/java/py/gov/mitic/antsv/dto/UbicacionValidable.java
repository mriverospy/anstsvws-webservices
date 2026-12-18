package py.gov.mitic.antsv.dto;

/**
 * Contrato minimo que necesita {@code UbicacionValidacionService}: los cuatro
 * codigos geograficos de un payload.
 *
 * <p>Existe para que el validador no dependa de
 * {@code ResultadoPsicofisicoRequestDTO}. Los DTOs que lleven estos cuatro campos
 * solo tienen que declarar {@code implements UbicacionValidable}: Lombok ya genera
 * los getters, no hace falta escribir nada mas.</p>
 */
public interface UbicacionValidable {

    /** Dato 8. Departamento del domicilio del evaluado. Obligatorio en la recepcion de resultados. */
    String getCodigoDepartamento();

    /** Dato 9. Distrito del domicilio del evaluado. Obligatorio en la recepcion de resultados. */
    String getCodigoDistrito();

    /** RF.OT7.3. Departamento donde opera el equipo. Obligatorio. */
    String getCodigoDepartamentoEquipo();

    /** RF.OT7.3. Distrito donde opera el equipo. Obligatorio. */
    String getCodigoDistritoEquipo();
}
