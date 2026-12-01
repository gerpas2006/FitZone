package es.safareyes.fitzone.scheduler;

import es.safareyes.fitzone.dto.GenerarCuotasResponse;
import es.safareyes.fitzone.service.CuotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class CuotaScheduler {

    private static final String ZONA = "Europe/Madrid";

    private final CuotaService cuotaService;

    // Se ejecuta el día 1 de cada mes a las 00:00 y genera las cuotas del mes actual.
    @Scheduled(cron = "0 0 0 1 * *", zone = ZONA)
    public void generarCuotasMensuales() {
        LocalDate hoy = LocalDate.now(ZoneId.of(ZONA));

        try {
            GenerarCuotasResponse resultado = cuotaService.generarCuotas(
                    hoy.getMonthValue(),
                    hoy.getYear()
            );
            log.info("Cuotas generadas automáticamente para {}/{}: {}",
                    hoy.getMonthValue(), hoy.getYear(), resultado);
        } catch (RuntimeException e) {
            log.error("Error generando automáticamente las cuotas de {}/{}",
                    hoy.getMonthValue(), hoy.getYear(), e);
        }
    }
}
