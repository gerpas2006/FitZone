package es.safareyes.fitzone.service;

import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.AccesoIntegracionResponseDto;
import es.safareyes.fitzone.dto.AccesoResponseDto;
import es.safareyes.fitzone.dto.AforoResponseDto;
import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import es.safareyes.fitzone.integracion.dto.ResultadoIntegracion;
import es.safareyes.fitzone.integracion.service.BonificacionParkingService;
import es.safareyes.fitzone.model.Acceso;
import es.safareyes.fitzone.model.Estado;
import es.safareyes.fitzone.model.EstadoCuota;
import es.safareyes.fitzone.model.Socio;
import es.safareyes.fitzone.repository.AccesoRepository;
import es.safareyes.fitzone.repository.CuotaRepository;
import es.safareyes.fitzone.repository.SocioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccesoService {

    public static final long AFORO_MAXIMO = 150;

    public static final String INACTIVO = "INACTIVO";
    public static final String CUOTA_PENDIENTE = "CUOTA_PENDIENTE";
    public static final String YA_DENTRO = "YA_DENTRO";
    public static final String AFORO_COMPLETO = "AFORO_COMPLETO";

    private final AccesoRepository accesoRepository;
    private final SocioRepository socioRepository;
    private final CuotaRepository cuotaRepository;
    private final BonificacionParkingService bonificacionParkingService;


    @Transactional
    public AccesoIntegracionResponseDto tornoEntrada(String dni) {
        // Sin un socio registrado no se puede guardar el intento.
        Socio socio = socioRepository.findByDni(normalizarDni(dni))
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado el socio con ese DNI"
                ));

        Acceso acceso = new Acceso();
        acceso.setSocio(socio);
        acceso.setFechaHoraEntrada(LocalDateTime.now());
        acceso.setFechaHoraSalida(null);
        acceso.setResultado(false);

        // Se comprueban las causas en orden y se devuelve el primer rechazo.
        String motivo = motivoRechazo(socio);

        if (motivo != null) {
            // Conserva el motivo para que el rechazo quede explicado.
            acceso.setMotivoRechazo(motivo);
            // También se guarda el intento rechazado en el historial. No se integra.
            Acceso guardado = accesoRepository.save(acceso);
            return AccesoIntegracionResponseDto.of(guardado,
                    ResultadoIntegracion.noAplica("PARKCONTROL", "El acceso no fue permitido"));
        }

        acceso.setResultado(true);
        acceso.setMotivoRechazo(null);

        // El acceso se registra SIEMPRE, antes de salir a la red.
        Acceso guardado = accesoRepository.save(acceso);

        // Acceso PERMITIDO: pedimos a ParkControl la hora gratis de gimnasio.
        // Pase lo que pase al otro lado, la entrada ya está registrada.
        ResultadoIntegracion integracion =
                bonificacionParkingService.bonificar(socio, guardado.getId());

        if (integracion.aplicado()) {
            guardado.setBonificacionParkingAplicada(true);
            guardado = accesoRepository.save(guardado);
        }

        return AccesoIntegracionResponseDto.of(guardado, integracion);
    }

    private String motivoRechazo(Socio socio) {
        if (socio.getEstado() != Estado.ACTIVO) {
            return INACTIVO;
        }

        LocalDate hoy = LocalDate.now();
        boolean cuotaPagada = cuotaRepository.existsBySocioIdAndMesAndAnioAndEstadoCuota(
                socio.getId(),
                hoy.getMonthValue(),
                hoy.getYear(),
                EstadoCuota.PAGADA
        );
        if (!cuotaPagada) {
            // Sin la cuota del mes pagada, se bloquea la entrada.
            return CUOTA_PENDIENTE;
        }

        if (accesoRepository.existsBySocioAndResultadoTrueAndFechaHoraSalidaIsNull(socio)) {
            return YA_DENTRO;
        }

        if (aforoActual() >= AFORO_MAXIMO) {
            return AFORO_COMPLETO;
        }

        return null;
    }


    @Transactional
    public AccesoResponseDto tornoSalida(String dni) {
        Socio socio = socioRepository.findByDni(normalizarDni(dni))
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado el socio con ese DNI"
                ));

        // Sin una entrada abierta, no hay salida que registrar.
        Acceso accesoAbierto = accesoRepository
                .findAccesosAbiertosBySocio(socio)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "El socio no tiene una entrada abierta"
                ));

        accesoAbierto.setFechaHoraSalida(LocalDateTime.now());

        return AccesoResponseDto.of(accesoRepository.save(accesoAbierto));
    }


    public long aforoActual() {
        LocalDate hoy = LocalDate.now();
        return accesoRepository.countEntradasAbiertasDelDia(
                hoy.atStartOfDay(),
                hoy.plusDays(1).atStartOfDay()
        );
    }

    public AforoResponseDto obtenerAforo() {
        return new AforoResponseDto(aforoActual(), AFORO_MAXIMO);
    }

    public Page<Acceso> obtenerSociosDentro(Pageable pageable) {
        LocalDate hoy = LocalDate.now();

        return accesoRepository.findSociosDentro(
                hoy.atStartOfDay(),
                hoy.plusDays(1).atStartOfDay(),
                pageable
        );
    }

    public Page<Acceso> obtenerAccesosRecientes(Pageable pageable) {
        return accesoRepository.findByOrderByFechaHoraEntradaDesc(pageable);
    }

    private String normalizarDni(String dni) {
        return dni == null ? null : dni.trim().toUpperCase();
    }
}
