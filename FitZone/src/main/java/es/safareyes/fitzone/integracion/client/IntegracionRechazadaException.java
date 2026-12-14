package es.safareyes.fitzone.integracion.client;

/** La otra API respondió con un 4xx: nos ha dicho que no. */
public class IntegracionRechazadaException extends RuntimeException {
    public IntegracionRechazadaException(String mensaje) {
        super(mensaje);
    }
}
