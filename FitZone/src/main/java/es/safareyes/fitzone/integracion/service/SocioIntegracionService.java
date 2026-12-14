package es.safareyes.fitzone.integracion.service;

import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import es.safareyes.fitzone.integracion.dto.EstadoSocioResponse;
import es.safareyes.fitzone.model.Estado;
import es.safareyes.fitzone.model.Socio;
import es.safareyes.fitzone.repository.CuotaRepository;
import es.safareyes.fitzone.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Regla del endpoint que FitZone EXPONE: dado un DNI, dice si es socio activo
 * y si está al corriente de pago. Lo consume CoffeeStation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SocioIntegracionService {

    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";

    private final SocioRepository socioRepository;
    private final CuotaRepository cuotaRepository;

    @Transactional(readOnly = true)
    public EstadoSocioResponse consultarEstado(String dni) {

        // 1 · Validar el formato del DNI (número + letra correcta). Si está mal → 400.
        String dniNormalizado = normalizar(dni);
        if (!dniBienFormado(dniNormalizado)) {
            throw new IllegalArgumentException("El DNI no tiene un formato válido");
        }

        // 2 · Buscar el socio. Si no existe → 404 (no es un error, es "ese DNI no es socio").
        Socio socio = socioRepository.findByDni(dniNormalizado)
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No hay ningún socio con ese DNI"));

        // 3 · ¿Está al corriente? Cuenta sus cuotas PENDIENTE cuyo mes ya venció.
        //     La del mes en curso todavía no le hace moroso. Cero vencidas = al corriente.
        LocalDate hoy = LocalDate.now();
        long cuotasVencidas = cuotaRepository.contarCuotasVencidasPendientes(
                socio.getId(), hoy.getYear(), hoy.getMonthValue());
        boolean alCorriente = cuotasVencidas == 0;

        // 4 · Devolver solo lo imprescindible: dni, si está ACTIVO, si está al día y el plan.
        boolean activo = socio.getEstado() == Estado.ACTIVO;
        String plan = socio.getPlan() != null && socio.getPlan().getTipoPlan() != null
                ? socio.getPlan().getTipoPlan().name()
                : null;

        log.info("Integración · consulta de socio {} · activo={} alCorriente={}",
                dniNormalizado, activo, alCorriente);

        return new EstadoSocioResponse(dniNormalizado, activo, alCorriente, plan);
    }

    private String normalizar(String dni) {
        return dni == null ? null : dni.trim().toUpperCase();
    }

    private boolean dniBienFormado(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]")) {
            return false;
        }
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = LETRAS_DNI.charAt(numero % 23);
        return dni.charAt(8) == letraEsperada;
    }
}
