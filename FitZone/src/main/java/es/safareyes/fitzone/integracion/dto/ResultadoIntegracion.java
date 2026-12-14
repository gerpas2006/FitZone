package es.safareyes.fitzone.integracion.dto;

/**
 * Los cuatro desenlaces posibles de una llamada a otra API.
 * El campo {@code aplicado} es el que mira tu servicio para saber si tiene
 * que hacer algo; el {@code detalle} es para la persona, no para el código.
 */
public record ResultadoIntegracion(String servicio,
                                    EstadoIntegracion estado,
                                    String detalle,
                                    boolean aplicado) {

    public static ResultadoIntegracion ok(String s, String d, boolean aplicado) {
        return new ResultadoIntegracion(s, EstadoIntegracion.OK, d, aplicado);
    }

    public static ResultadoIntegracion noAplica(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.NO_APLICA, d, false);
    }

    public static ResultadoIntegracion rechazado(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.RECHAZADO, d, false);
    }

    public static ResultadoIntegracion noDisponible(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.NO_DISPONIBLE, d, false);
    }
}
