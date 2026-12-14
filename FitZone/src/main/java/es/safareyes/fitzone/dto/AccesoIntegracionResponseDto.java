package es.safareyes.fitzone.dto;

import es.safareyes.fitzone.integracion.dto.ResultadoIntegracion;
import es.safareyes.fitzone.model.Acceso;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Respuesta de la entrada al torno: los mismos campos del acceso de siempre
 * (para no romper nada) más el bloque {@code integracion}, que cuenta qué pasó
 * con la bonificación de ParkControl en los cuatro desenlaces
 * (OK, NO_APLICA, RECHAZADO, NO_DISPONIBLE).
 */
public record AccesoIntegracionResponseDto(
        UUID id,
        LocalDateTime fechaHoraEntrada,
        LocalDateTime fechaHoraSalida,
        boolean resultado,
        String estadoAcceso,
        String motivoRechazo,
        boolean bonificacionParkingAplicada,
        UUID socioId,
        String socioNombre,
        ResultadoIntegracion integracion
) {

    public static AccesoIntegracionResponseDto of(Acceso acceso, ResultadoIntegracion integracion) {
        return new AccesoIntegracionResponseDto(
                acceso.getId(),
                acceso.getFechaHoraEntrada(),
                acceso.getFechaHoraSalida(),
                acceso.isResultado(),
                acceso.isResultado() ? "PERMITIDO" : "DENEGADO",
                acceso.getMotivoRechazo(),
                acceso.isBonificacionParkingAplicada(),
                acceso.getSocio().getId(),
                acceso.getSocio().getUsuario().getNombre(),
                integracion
        );
    }
}
