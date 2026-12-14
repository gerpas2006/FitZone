package es.safareyes.fitzone.integracion.client;

/** La otra API respondió con un 5xx o no estaba disponible. */
public class IntegracionNoDisponibleException extends RuntimeException {
    public IntegracionNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
