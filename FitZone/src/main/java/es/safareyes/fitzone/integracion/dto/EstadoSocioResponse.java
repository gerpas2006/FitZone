package es.safareyes.fitzone.integracion.dto;

/**
 * Contrato B · lo que FitZone RESPONDE cuando le preguntan por un socio.
 * Solo el DNI, su estado y su plan: nada de nombre, teléfono ni importes
 * (principio de minimización del RGPD).
 */
public record EstadoSocioResponse(
        String dni,
        boolean socioActivo,
        boolean cuotaAlCorriente,
        String plan) {
}
