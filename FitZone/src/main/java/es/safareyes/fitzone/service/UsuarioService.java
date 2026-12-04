package es.safareyes.fitzone.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.model.Usuario;
import es.safareyes.fitzone.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Page<Usuario> findAll(Pageable pageable) {
        return usuarioRepository.findAllByOrderByRolAscNombreAscApellidosAsc(pageable);
    }
}
