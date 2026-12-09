package es.safareyes.fitzone.repository;

import es.safareyes.fitzone.model.Estado;
import es.safareyes.fitzone.model.Plan;
import es.safareyes.fitzone.model.Socio;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;

@Repository
public interface SocioRepository extends JpaRepository<Socio, UUID>, JpaSpecificationExecutor<Socio> {

    @EntityGraph(attributePaths = {"usuario", "plan"})
    Optional<Socio> findByDni(String dni);
    @EntityGraph(attributePaths = {"usuario", "plan"})
    Page<Socio> findByUsuario_NombreContainingIgnoreCase(String nombre, Pageable pageable);
    boolean existsByEmailIgnoreCase(String email);

    Optional<Socio> findByEmailIgnoreCase(String email);

    boolean existsByDni(String dni);

    boolean existsByMatricula(String matricula);

    boolean existsByTelefono(String telefono);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    boolean existsByMatriculaAndIdNot(String matricula, UUID id);

    boolean existsByTelefonoAndIdNot(String telefono, UUID id);

    /**
     * Socios con la cuota de ese mes pendiente.
     * Las cuotas (colección) no se cargan aquí porque Hibernate no puede paginar
     * en la base de datos con un JOIN FETCH de una colección; se cargan después
     * dentro de la transacción del servicio.
     */
    @EntityGraph(attributePaths = {"plan", "usuario"})
    @Query("""
        SELECT s
        FROM Socio s
        WHERE EXISTS (
            SELECT c.id
            FROM Cuota c
            WHERE c.socio = s
              AND c.mes = :mes
              AND c.anio = :anio
              AND c.estadoCuota = es.safareyes.fitzone.model.EstadoCuota.PENDIENTE
        )
        """)
    Page<Socio> findSociosConCuotaPendiente(
            @Param("mes") Integer mes,
            @Param("anio") Integer anio,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"plan"})
    Optional<Socio> findWithPlanById(UUID id);

    @EntityGraph(attributePaths = {"usuario", "plan"})
    Optional<Socio> findByUsuario_Id(UUID usuarioId);

    @EntityGraph(attributePaths = {"usuario", "plan"})
    @Override
    List<Socio> findAll();

    @EntityGraph(attributePaths = {"usuario", "plan"})
    @Override
    Page<Socio> findAll(Pageable pageable);

    @Query("""
    SELECT s
    FROM Socio s
    JOIN FETCH s.plan
    LEFT JOIN FETCH s.usuario
    WHERE s.id = :id
    """)
    Optional<Socio> findWithPlanAndUsuarioById(@Param("id") UUID id);








}

