package es.safareyes.fitzone.repository;

import es.safareyes.fitzone.dto.IngresosPorMesPlan;
import es.safareyes.fitzone.model.Cuota;
import es.safareyes.fitzone.model.EstadoCuota;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CuotaRepository extends JpaRepository<Cuota, UUID> {

    boolean existsBySocioIdAndMesAndAnioAndEstadoCuota(
            UUID socioId,
            Integer mes,
            Integer anio,
            EstadoCuota estadoCuota
    );

    boolean existsBySocioIdAndMesAndAnio(
            UUID socioId,
            Integer mes,
            Integer anio
    );

    @EntityGraph(attributePaths = {"socio", "socio.usuario", "plan"})
    Page<Cuota> findBySocio_Id(UUID id, Pageable pageable);


    @Query("""
    SELECT new es.safareyes.fitzone.dto.IngresosPorMesPlan(
        c.mes,
        c.anio,
        c.plan.nombre,
        SUM(c.importe)
    )
    FROM Cuota c
    WHERE c.anio = :anio
      AND c.estadoCuota = es.safareyes.fitzone.model.EstadoCuota.PAGADA
    GROUP BY c.mes, c.anio, c.plan.nombre
    ORDER BY c.mes, c.plan.nombre
    """)
    List<IngresosPorMesPlan> obtenerIngresosPorMesYPlan(
            @Param("anio") Integer anio
    );

    long countBySocioIdAndEstadoCuota(
            UUID socioId,
            EstadoCuota estadoCuota
    );



    @EntityGraph(attributePaths = {"socio", "socio.usuario", "plan"})
    Page<Cuota> findBySocio_Usuario_Id(UUID usuarioId, Pageable pageable);

    /** Todas las cuotas con su socio y su plan (el orden lo pone el Pageable). */
    @EntityGraph(attributePaths = {"socio", "socio.usuario", "plan"})
    @Override
    Page<Cuota> findAll(Pageable pageable);

    Optional<Cuota> findBySocioIdAndMesAndAnio(
            UUID socioId,
            Integer mes,
            Integer anio
    );

    @EntityGraph(attributePaths = {"socio", "socio.usuario", "plan"})
    Page<Cuota> findBySocio_Usuario_NombreIgnoreCase(String nombre, Pageable pageable);

    @Query("""
    SELECT c
    FROM Cuota c
    JOIN FETCH c.socio s
    JOIN FETCH s.usuario
    JOIN FETCH c.plan
    WHERE c.id = :id
    """)
    Optional<Cuota> findWithSocioAndPlanById(@Param("id") UUID id);

    boolean existsByMesAndAnio(Integer mes, Integer anio);

    /**
     * Cuenta las cuotas PENDIENTE de un socio cuyo mes ya venció (meses anteriores
     * al actual). La cuota del mes en curso no cuenta como morosidad. Cero = al corriente.
     */
    @Query("""
        SELECT COUNT(c)
        FROM Cuota c
        WHERE c.socio.id = :socioId
          AND c.estadoCuota = es.safareyes.fitzone.model.EstadoCuota.PENDIENTE
          AND (c.anio < :anio OR (c.anio = :anio AND c.mes < :mes))
        """)
    long contarCuotasVencidasPendientes(
            @Param("socioId") UUID socioId,
            @Param("anio") Integer anio,
            @Param("mes") Integer mes
    );
}
