package es.safareyes.fitzone.controller;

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
    public ResponseEntity<List<UsuarioResponseDto>> listarUsuarios() {
        return ResponseEntity.ok(
                usuarioService.findAll()
                        .stream()
                        .map(UsuarioResponseDto::of)
                        .toList()
        );
    }
}
