package es.safareyes.fitzone.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.UsuarioResponseDto;
import es.safareyes.fitzone.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/listar")
    public ResponseEntity<Page<UsuarioResponseDto>> listarUsuarios(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                usuarioService.findAll(pageable).map(UsuarioResponseDto::of)
        );
    }
}
