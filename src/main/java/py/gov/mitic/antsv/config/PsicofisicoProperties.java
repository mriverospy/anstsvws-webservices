package py.gov.mitic.antsv.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Parametros de la recepcion de resultados psicofisicos ({@code public.psicofisico.*}).
 */
@ConfigurationProperties(prefix = "public.psicofisico")
public record PsicofisicoProperties(

        /** Tamanio maximo del PDF firmado, en megabytes. */
        @DefaultValue("10") int tamanioMaximoPdfMb,

        /** Tamanio maximo de las imagenes (foto y firmas), en megabytes. */
        @DefaultValue("2") int tamanioMaximoImagenMb,

        /**
         * RF.OT7.1 pide transmision "en tiempo real". Se acepta un desfasaje por cortes
         * de conectividad, pero pasado este limite la transmision se rechaza para que la
         * EPSM tenga que justificar el atraso por mesa de entrada.
         */
        @DefaultValue("48") int toleranciaTransmisionHoras,

        /**
         * Tolerancia de reloj adelantado del equipo, en minutos, antes de considerar
         * que la fecha del examen es futura.
         */
        @DefaultValue("5") int toleranciaRelojMinutos,

        /**
         * RF.OT7.4: exige que el codigo de EPSM del payload coincida con el del usuario
         * autenticado. Solo se apaga en ambientes de prueba.
         */
        @DefaultValue("true") boolean validarEpsmDelToken,

        /**
         * Rechaza el PDF cuando no se le detecta una firma electronica embebida.
         * La deteccion es por estructura del documento, no valida el certificado.
         */
        @DefaultValue("true") boolean exigirPdfFirmado
) {

    public long tamanioMaximoPdfBytes() {
        return (long) tamanioMaximoPdfMb * 1024 * 1024;
    }

    public long tamanioMaximoImagenBytes() {
        return (long) tamanioMaximoImagenMb * 1024 * 1024;
    }
}
