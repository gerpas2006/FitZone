package es.safareyes.fitzone.integracion.client.dto;

import java.math.BigDecimal;

/** Lo que ParkControl DEVUELVE. Los minutos los decide él, no nosotros. */
public record BonificacionResponse(
        String matricula,
        Long ticketId,
        String promocion,
        int minutosAplicados,
        BigDecimal importeActual) {
}
