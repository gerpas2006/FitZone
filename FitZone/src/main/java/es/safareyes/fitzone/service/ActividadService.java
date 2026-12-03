package es.safareyes.fitzone.service;

import es.safareyes.fitzone.dto.ActividadResponseDto;
import es.safareyes.fitzone.dto.CrearActividadRequest;
import es.safareyes.fitzone.model.Monitor;
import es.safareyes.fitzone.repository.MonitorRepository;
import org.springframework.transaction.annotation.Transactional;
import es.safareyes.fitzone.model.Actividad;
import es.safareyes.fitzone.repository.ActividadRepository;
import es.safareyes.fitzone.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActividadService {

    private final ActividadRepository actividadRepository;
    private final ReservaRepository reservaRepository;
    private final MonitorRepository monitorRepository;


    public List<ActividadResponseDto> actividadesDelDia(
            LocalDate fecha
    ) {
        LocalDateTime inicio = fecha.atStartOfDay();

        LocalDateTime fin = inicio.plusDays(1);

        List<ActividadResponseDto> actividadesDisponibles =
                actividadRepository.findActividadesDelDia(inicio, fin);

        if (actividadesDisponibles.isEmpty()) {
            throw new ElementoNoEncontrado(
                    "No hay actividades libres para ese día"
            );
        }

        return actividadesDisponibles;
    }

    /**
     * Lista las próximas actividades (desde ahora en adelante), ordenadas por fecha.
     * Es pública: la usan la página pública y el resto de pantallas como listado por defecto.
     * Si no hay ninguna devuelve una lista vacía (no es un error).
     */
    public List<ActividadResponseDto> proximasActividades() {
        return actividadRepository.findProximasActividades(LocalDateTime.now());
    }

    /**
     * Crea una actividad nueva (solo administrador).
     *
     * - El monitor tiene que existir (404 si no).
     * - No puede haber otra actividad con el mismo nombre, porque la columna es única (409).
     * El resto de reglas (fecha futura, duración y aforo) las valida el record con @Valid.
     *
     * @return la actividad creada, con 0 reservas y todas las plazas libres.
     */
    @Transactional
    public ActividadResponseDto crearActividad(CrearActividadRequest request) {
        Monitor monitor = monitorRepository
                .findById(request.monitorId())
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado el monitor"
                ));

        if (actividadRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            // El GlobalExceptionHandler convierte IllegalStateException en 409 Conflict
            throw new IllegalStateException(
                    "Ya existe una actividad con el nombre " + request.nombre().trim()
            );
        }

        Actividad guardada = actividadRepository.save(
                CrearActividadRequest.toEntity(request, monitor)
        );

        return ActividadResponseDto.of(guardada, 0);
    }
}
