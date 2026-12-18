package py.gov.mitic.antsv.security;

/**
 * Distingue los dos tokens que emite el sistema. Viaja en el claim {@code tipo}
 * para que un refresh token no pueda usarse como access token ni al reves.
 */
public enum TipoTokenEnum {

    ACCESO,
    REFRESCO
}
