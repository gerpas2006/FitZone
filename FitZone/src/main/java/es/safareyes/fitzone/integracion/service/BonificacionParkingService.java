package es.safareyes.fitzone.integracion.service;

import es.safareyes.fitzone.integracion.client.IntegracionNoDisponibleException;
import es.safareyes.fitzone.integracion.client.IntegracionRechazadaException;
import es.safareyes.fitzone.integracion.client.ParkControlClient;
import es.safareyes.fitzone.integracion.client.dto.BonificacionResponse;
import es.safareyes.fitzone.integracion.client.dto.CrearBonificacionRequest;
import es.safareyes.fitzone.integracion.dto.ResultadoIntegracion;
import es.safareyes.fitzone.model.Socio;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Envuelve la llamada a ParkControl y traduce los cuatro desenlaces.
 * La integración NUNCA tumba la operación: el acceso se registra siempre.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BonificacionParkingService {

    private static final String SERVICIO = "PARKCONTROL";

    private final ParkControlClient parkControlClient;

    public ResultadoIntegracion bonificar(Socio socio, UUID accesoId) {

        // 1 · Si el socio no tiene matrícula, no hay nada que integrar: no se llama.
        if (socio.getMatricula() == null || socio.getMatricula().isBlank()) {
            return ResultadoIntegracion.noAplica(
                    SERVICIO, "El socio no tiene matrícula registrada");
        }

        try {
            // 2 · Montar la petición: matrícula, origen FITZONE y referencia del acceso.
            CrearBonificacionRequest peticion = new CrearBonificacionRequest(
                    socio.getMatricula(),
                    "FITZONE",
                    "ACC-" + accesoId);

            BonificacionResponse respuesta = parkControlClient.aplicar(peticion);

            // 3 · Todo bien: contamos los minutos que ParkControl ha aplicado.
            return ResultadoIntegracion.ok(
                    SERVICIO,
                    "Bonificación de parking aplicada: " + respuesta.minutosAplicados() + " minutos",
                    true);

        } catch (IntegracionRechazadaException e) {
            // 4 · Lo normal: sin ticket activo (404) o ya aplicada (409). No es un fallo.
            log.warn("ParkControl rechazó la bonificación para {}: {}",
                    socio.getMatricula(), e.getMessage());
            return ResultadoIntegracion.rechazado(
                    SERVICIO, "ParkControl no aplicó la bonificación");

        } catch (IntegracionNoDisponibleException | FeignException e) {
            // 5 · El aparcamiento no responde (5xx, timeout o apagado).
            log.error("ParkControl no disponible para {}: {}",
                    socio.getMatricula(), e.getMessage());
            return ResultadoIntegracion.noDisponible(
                    SERVICIO, "ParkControl no está disponible");
        }
    }
}
