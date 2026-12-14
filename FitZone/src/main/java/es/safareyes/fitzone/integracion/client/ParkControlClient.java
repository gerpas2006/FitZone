package es.safareyes.fitzone.integracion.client;

import es.safareyes.fitzone.integracion.client.dto.BonificacionResponse;
import es.safareyes.fitzone.integracion.client.dto.CrearBonificacionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Contrato C · lo que FitZone CONSUME de ParkControl.
 * No hay clase que implemente esto: Spring fabrica el bean al arrancar.
 */
@FeignClient(name = "parkcontrol",
        url = "${safareyes.parkcontrol.url}",
        configuration = ClienteIntegracionConfig.class)
public interface ParkControlClient {

    @PostMapping("/api/v1/integracion/bonificaciones")
    BonificacionResponse aplicar(@RequestBody CrearBonificacionRequest peticion);
}
