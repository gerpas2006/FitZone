package es.safareyes.fitzone.integracion.client.dto;

/** Lo que FitZone ENVÍA a ParkControl. Solo lo imprescindible: ni minutos ni nada más. */
public record CrearBonificacionRequest(String matricula, String origen, String referencia) {
}
