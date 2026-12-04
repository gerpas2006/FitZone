package es.safareyes.fitzone.controller;

import es.safareyes.fitzone.dto.*;
import es.safareyes.fitzone.model.Estado;
import es.safareyes.fitzone.model.Socio;
import es.safareyes.fitzone.service.SocioService;
import jakarta.validation.Valid;
import es.safareyes.fitzone.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/socio")
@RequiredArgsConstructor
public class SocioController {

    private final SocioService socioService;

    @GetMapping("/mi-perfil")
    public ResponseEntity<SocioPerfilResponseDto> miPerfil(
            @AuthenticationPrincipal Usuario usuario
    ) {
        Socio socio = socioService.buscarPerfilPorUsuario(usuario.getId());
        return ResponseEntity.ok(SocioPerfilResponseDto.of(socio));
    }

    /** El socio que ha iniciado sesión edita sus propios datos. */
    @PutMapping("/mi-perfil")
    public ResponseEntity<SocioPerfilResponseDto> editarMiPerfil(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody MiPerfilEditarDto datos
    ) {
        Socio socio = socioService.editarMiPerfil(usuario.getId(), datos);
        return ResponseEntity.ok(SocioPerfilResponseDto.of(socio));
    }

    @GetMapping("/buscar/dni/{dni}")
    public ResponseEntity<SocioResponseDto> buscarPorDni(@PathVariable String dni){
            return ResponseEntity.ok(SocioResponseDto.of(socioService.findByDni(dni)));
    }

    @GetMapping("/buscar/nombre/{nombre}")
    public ResponseEntity<Page<SocioResponseDto>> buscarPorNombre(
            @PathVariable String nombre,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                socioService.buscarSocioPorNombre(nombre, pageable).map(SocioResponseDto::of)
        );
    }


    @GetMapping("/filtrar")
    public ResponseEntity<Page<SocioResponseDto>> filtrarSocios(
            @PageableDefault(
                    size = 10,
                    page = 0,
                    direction = Sort.Direction.ASC,
                    sort = "fechaAlta"
            ) Pageable pageable,
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin,
            @RequestParam(required = false) UUID planId,
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) String nombre


            ) {
        SocioFIltradoDto filtro = new SocioFIltradoDto(
                estado,
                fechaInicio,
                fechaFin,
                planId,
                nombre,
                dni
        );

        Page<SocioResponseDto> resultado = socioService
                .filtrar(pageable, filtro)
                .map(SocioResponseDto::of);

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/buscar/id/{id}")
    public ResponseEntity<SocioResponseDto> fichaSocioId(
            @PathVariable UUID id,
            @AuthenticationPrincipal Usuario usuario
    ){
        socioService.comprobarAccesoPropio(usuario, id);
        return ResponseEntity.ok(SocioResponseDto.of(socioService.buscarFichaSocio(id)));
    }

    @PutMapping("/editar/{id}")
    public ResponseEntity<SocioResponseDto> editarSocio(@PathVariable UUID id, @Valid @RequestBody SocioEditarDto socioEditarDto){
        return ResponseEntity.ok(SocioResponseDto.of(socioService.editarSocio(id,socioEditarDto)));
    }

    @PatchMapping("/estado/{id}")
    public ResponseEntity<SocioResponseDto> cambiarEstado(@PathVariable UUID id){
        return ResponseEntity.ok(SocioResponseDto.of(socioService.activarDesactivarSocio(id)));
    }

    @GetMapping("/cuotas/{id}")
    public ResponseEntity<Page<CuotaResponseDto>> listarCuotasSocio(
            @PathVariable UUID id,
            @PageableDefault(size = 10, sort = {"anio", "mes"}, direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal Usuario usuario
    ) {
        socioService.comprobarAccesoPropio(usuario, id);
        Page<CuotaResponseDto> cuotas = socioService
                .obtenerHistorialPorSocio(id, pageable)
                .map(CuotaResponseDto::of);

        return ResponseEntity.ok(cuotas);
    }

    @GetMapping("/cuotas/pendientes")
    public ResponseEntity<Page<SocioMorosoResponseDto>> listaMorosos(
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                socioService.obtenerSociosMorosos(mes, anio, pageable)
        );
    }

    @GetMapping("/listar")
    public ResponseEntity<Page<SocioResponseDto>> listarSocios(
            @PageableDefault(size = 10, sort = "fechaAlta", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(socioService.findAll(pageable).map(SocioResponseDto::of));
    }


}
