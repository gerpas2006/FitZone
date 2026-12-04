package es.safareyes.fitzone.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    Page<Usuario> findAllByOrderByRolAscNombreAscApellidosAsc(Pageable pageable);
}
