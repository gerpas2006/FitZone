package es.safareyes.fitzone.controller;

import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.CuotaResponseDto;
import es.safareyes.fitzone.dto.GenerarCuotasResponse;
import es.safareyes.fitzone.dto.IngresosPorMesPlan;
import es.safareyes.fitzone.model.Cuota;
import es.safareyes.fitzone.model.Usuario;
import es.safareyes.fitzone.service.CuotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cuota")
@RequiredArgsConstructor
public class CuotaController {

    private final CuotaService cuotaService;

    @PostMapping("/pagar/{id}")
    public ResponseEntity<CuotaResponseDto> pagarCuota(@PathVariable UUID id){
        return ResponseEntity.ok(CuotaResponseDto.of(cuotaService.registrarPago(id)));
    }

    @GetMapping("/informes/ingresos")
    public ResponseEntity<List<IngresosPorMesPlan>> obtenerIngresos(
            @RequestParam Integer anio
    ) {
        return ResponseEntity.ok(
                cuotaService.obtenerIngresosPorMesYPlan(anio)
        );
    }

    @PostMapping("/generar")
    public ResponseEntity<GenerarCuotasResponse> generarCuotas(
            @RequestParam Integer mes,
            @RequestParam Integer anio
    ) {
        return ResponseEntity.ok(
                cuotaService.generarCuotas(mes, anio)
        );
    }

    @GetMapping("/mis-cuotas")
    public ResponseEntity<Page<CuotaResponseDto>> listarMisCuotas(
            @AuthenticationPrincipal Usuario usuario,
            @PageableDefault(size = 10, sort = {"anio", "mes"}, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
                cuotaService.listarMisCuotas(usuario, pageable).map(CuotaResponseDto::of)
        );
    }

    @GetMapping("/todas-las-cuotas")
    public ResponseEntity<Page<CuotaResponseDto>> listarTodasLasCuotas(
            @PageableDefault(size = 10, sort = {"anio", "mes"}, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
                cuotaService.listarTodasLasCuotas(pageable).map(CuotaResponseDto::of)
        );
    }

    @GetMapping("/buscar/{nombre}")
    public ResponseEntity<Page<CuotaResponseDto>> buscarCuotaSocio(
            @PathVariable String nombre,
            @PageableDefault(size = 10, sort = {"anio", "mes"}, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
                cuotaService.buscarCuotaNombreSocio(nombre, pageable).map(CuotaResponseDto::of)
        );
    }



}
