package es.safareyes.fitzone.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.CrearReservaRequest;
import es.safareyes.fitzone.dto.ReservaResponseDto;
import es.safareyes.fitzone.model.Usuario;
import es.safareyes.fitzone.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reserva")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping("/mis-reservas")
    public ResponseEntity<List<ReservaResponseDto>> listarMisReservas(
            @AuthenticationPrincipal Usuario usuario
    ) {
        return ResponseEntity.ok(reservaService.listarMisReservas(usuario));
    }

    @PostMapping("/reservar")
    public ResponseEntity<ReservaResponseDto> crearReserva(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody CrearReservaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservaService.crearReserva(usuario, request));
    }

    @GetMapping("/mis-reservas")
    public ResponseEntity<Page<ReservaResponseDto>> listarMisReservas(
            @AuthenticationPrincipal Usuario usuario,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(reservaService.listarMisReservas(usuario, pageable));
    }

    /**
     * Cancela una reserva del socio autenticado (se quita de la actividad).
     * Devuelve 204 No Content: la operación ha ido bien y no hay nada que devolver.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarReserva(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID id
    ) {
        reservaService.cancelarReserva(usuario, id);
        return ResponseEntity.noContent().build();
    }
}
