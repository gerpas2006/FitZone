package es.safareyes.fitzone.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import es.safareyes.fitzone.dto.GenerarCuotasResponse;
import es.safareyes.fitzone.dto.IngresosPorMesPlan;
import es.safareyes.fitzone.model.*;
import es.safareyes.fitzone.repository.CuotaRepository;
import es.safareyes.fitzone.repository.SocioRepository;
import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CuotaService {

    private final CuotaRepository cuotaRepository;
    private final SocioRepository socioRepository;


    public Page<Cuota> listarMisCuotas(Usuario usuario, Pageable pageable) {
        return cuotaRepository.findBySocio_Usuario_Id(usuario.getId(), pageable);
    }

    public Page<Cuota> listarTodasLasCuotas(Pageable pageable) {
        return cuotaRepository.findAll(pageable);
    }

    @Transactional
    public Cuota registrarPago(UUID cuotaId) {
        Cuota cuota = cuotaRepository.findWithSocioAndPlanById(cuotaId)
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado ninguna cuota con ese id"
                ));

        if (cuota.getEstadoCuota() == EstadoCuota.PAGADA) {
            // Evita volver a registrar un pago ya confirmado.
            throw new IllegalStateException("La cuota ya está pagada");
        }

        cuota.setEstadoCuota(EstadoCuota.PAGADA);
        cuota.setFechaPago(LocalDateTime.now());

        cuotaRepository.save(cuota);

        return cuota;
    }


    @Transactional
    public List<IngresosPorMesPlan> obtenerIngresosPorMesYPlan(
            Integer anio
    ) {
        return cuotaRepository.obtenerIngresosPorMesYPlan(anio);
    }

    private void validarPeriodo(Integer mes, Integer anio) {
        if (mes == null || mes < 1 || mes > 12) {
            // El mes debe ser un valor válido del calendario.
            throw new IllegalArgumentException(
                    "El mes debe estar comprendido entre 1 y 12"
            );
        }

        if (anio == null || anio < 2000) {
            // Rechaza años nulos o anteriores al rango admitido.
            throw new IllegalArgumentException(
                    "El año no es válido"
            );
        }
    }

    @Transactional
    public GenerarCuotasResponse generarCuotas(Integer mes, Integer anio) {
        validarPeriodo(mes, anio);

        int cuotasCreadas = 0;
        int sociosInactivos = 0;
        long cuotasPendientes;

        List<Socio> socios = socioRepository.findAll();

        // Desactiva socios activos que acumulan dos o más cuotas pendientes.
        for (Socio socio : socios) {
            cuotasPendientes = cuotaRepository
                    .countBySocioIdAndEstadoCuota(
                            socio.getId(),
                            EstadoCuota.PENDIENTE
                    );

            if (cuotasPendientes >= 2 && socio.getEstado() == Estado.ACTIVO) {
                socio.setEstado(Estado.INACTIVO);
                socioRepository.save(socio);
                sociosInactivos++;
            }
        }

        // Genera una sola cuota por socio y periodo, solo para socios activos.
        for (Socio socio : socios) {
            if (socio.getEstado() != Estado.ACTIVO) {
                continue;
            }

            boolean yaTieneCuota = cuotaRepository
                    .existsBySocioIdAndMesAndAnio(
                            socio.getId(),
                            mes,
                            anio
                    );

            if (yaTieneCuota) {
                // No duplica cuotas para el mismo socio, mes y año.
                continue;
            }

            Cuota cuota = new Cuota();
            cuota.setMes(mes);
            cuota.setAnio(anio);
            cuota.setImporte(socio.getPlan().getPrecioMensual());
            cuota.setEstadoCuota(EstadoCuota.PENDIENTE);
            cuota.setSocio(socio);
            cuota.setPlan(socio.getPlan());

            cuotaRepository.save(cuota);
            cuotasCreadas++;
        }

        // Si ya estaban todas creadas se devuelve 0 en vez de lanzar un error:
        // una excepción aquí desharía (rollback) los socios marcados como INACTIVO.
        return new GenerarCuotasResponse(
                mes,
                anio,
                cuotasCreadas,
                sociosInactivos
        );

    }

    public Page<Cuota> buscarCuotaNombreSocio(String nombre, Pageable pageable) {
        return cuotaRepository.findBySocio_Usuario_NombreIgnoreCase(nombre, pageable);
    }
}