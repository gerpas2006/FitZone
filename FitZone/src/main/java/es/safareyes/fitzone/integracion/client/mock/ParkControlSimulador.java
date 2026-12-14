package es.safareyes.fitzone.integracion.client.mock;

import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import es.safareyes.fitzone.integracion.client.dto.BonificacionResponse;
import es.safareyes.fitzone.integracion.client.dto.CrearBonificacionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * ParkControl de mentira para probar sin el compañero. Solo existe con el
 * perfil "mock" activo. Tu ruta expuesta (/socios/{dni}/estado) y esta
 * (/bonificaciones) son distintas, así que no chocan.
 *
 * Como vive detrás de tu propio ApiKeyFilter, de paso compruebas que tu
 * RequestInterceptor manda bien la clave (si no, te saldría un 401).
 *
 * Disparadores por matrícula:
 *   9… → tarda 5 s (timeout, salta el readTimeout de 3 s → NO_DISPONIBLE)
 *   0… → 404 (sin ticket activo → RECHAZADO)
 *   5… → 500 (fallo del servidor → NO_DISPONIBLE)
 *   resto → 200 con 60 minutos aplicados (OK)
 */
@RestController
@RequestMapping("/api/v1/integracion")
@Profile("mock")
@Slf4j
public class ParkControlSimulador {

    @PostMapping("/bonificaciones")
    public BonificacionResponse aplicar(@RequestBody CrearBonificacionRequest peticion)
            throws InterruptedException {
        String m = peticion.matricula();
        log.info("SIMULADOR ParkControl · bonificación para {}", m);

        if (m.startsWith("9")) {
            Thread.sleep(5000);                                   // timeout
        }
        if (m.startsWith("0")) {
            throw new ElementoNoEncontrado("Sin ticket activo");  // 404
        }
        if (m.startsWith("5")) {
            throw new RuntimeException("Fallo simulado");         // 500
        }
        return new BonificacionResponse(m, 842L, "GIMNASIO", 60, new BigDecimal("1.35"));
    }
}
