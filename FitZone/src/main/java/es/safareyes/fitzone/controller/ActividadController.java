package es.safareyes.fitzone.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.ActividadResponseDto;
import es.safareyes.fitzone.dto.CrearActividadRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import es.safareyes.fitzone.service.ActividadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/actividad")
@RequiredArgsConstructor
public class ActividadController {

    private final ActividadService actividadService;

    /**
     * Próximas actividades (de ahora en adelante). Pública: no necesita token.
     */
    @GetMapping("/proximas")
    public ResponseEntity<Page<ActividadResponseDto>> listarProximasActividades(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(actividadService.proximasActividades(pageable));
    }

    /**
     * Filtra las actividades con plazas libres de un día concreto. Pública.
     */
    @GetMapping("/disponibles")
    public ResponseEntity<Page<ActividadResponseDto>> buscarActividadesDisponibles(
            @RequestParam(required = false) LocalDate fecha,
            @RequestParam(required = false) LocalDateTime fechaHora,
            @PageableDefault(size = 10) Pageable pageable
    ){
        if (fecha == null && fechaHora == null) {
            throw new IllegalArgumentException("Indica el parámetro fecha (yyyy-MM-dd)");
        }
        LocalDate dia = fecha != null ? fecha : fechaHora.toLocalDate();
        return ResponseEntity.ok(actividadService.actividadesDelDia(dia, pageable));
    }

    /**
     * Crea una actividad nueva. Solo ADMIN (ver SecurityConfig).
     * Devuelve 201 Created con la actividad creada.
     */
    @PostMapping("/crear")
    public ResponseEntity<ActividadResponseDto> crearActividad(
            @Valid @RequestBody CrearActividadRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(actividadService.crearActividad(request));
    }
}
