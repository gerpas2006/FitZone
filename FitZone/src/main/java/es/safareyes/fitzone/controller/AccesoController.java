package es.safareyes.fitzone.controller;

import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.AccesoIntegracionResponseDto;
import es.safareyes.fitzone.dto.AccesoResponseDto;
import es.safareyes.fitzone.dto.AforoResponseDto;
import es.safareyes.fitzone.dto.SocioDentroDto;
import es.safareyes.fitzone.service.AccesoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/acceso")
@RequiredArgsConstructor
public class AccesoController {

    private final AccesoService accesoService;

    @PostMapping("/entrada/{dni}")
    public ResponseEntity<AccesoIntegracionResponseDto> tornoEntrada(@PathVariable String dni) {
        return ResponseEntity.ok(
                accesoService.tornoEntrada(dni)
        );
    }

    @PostMapping("/salida/{dni}")
    public ResponseEntity<AccesoResponseDto> tornoSalida(@PathVariable String dni) {
        return ResponseEntity.ok(
                accesoService.tornoSalida(dni)
        );
    }

    @GetMapping("/contar/aforo")
    public ResponseEntity<AforoResponseDto> contarAforo() {
        return ResponseEntity.ok(
                accesoService.obtenerAforo()
        );
    }
    @GetMapping("/dentro")
    public ResponseEntity<Page<SocioDentroDto>> genteDentroGym(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                accesoService.obtenerSociosDentro(pageable)
                        .map(acceso -> SocioDentroDto.of(acceso.getSocio()))
        );
    }

    @GetMapping("/reciente")
    public ResponseEntity<Page<AccesoResponseDto>> accesosRecientes(@PageableDefault(size = 10) Pageable pageable){
        return ResponseEntity.ok(
                accesoService.obtenerAccesosRecientes(pageable).map(AccesoResponseDto::of)
        );
    }
}
