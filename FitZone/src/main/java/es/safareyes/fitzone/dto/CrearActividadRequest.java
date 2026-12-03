package es.safareyes.fitzone.dto;

import es.safareyes.fitzone.model.Actividad;
import es.safareyes.fitzone.model.Monitor;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Datos que envía el administrador para crear una actividad dirigida.
 */
public record CrearActividadRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede tener más de 100 caracteres")
        String nombre,

        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La actividad debe ser en el futuro")
        LocalDateTime fechaHora,

        @NotNull(message = "La duración es obligatoria")
        @Min(value = 15, message = "La duración mínima es de 15 minutos")
        @Max(value = 240, message = "La duración máxima es de 240 minutos")
        Integer duracionMinutos,

        @NotBlank(message = "La sala es obligatoria")
        String sala,

        @NotNull(message = "El aforo es obligatorio")
        @Min(value = 1, message = "El aforo mínimo es 1")
        @Max(value = 100, message = "El aforo máximo es 100")
        Integer aforoMaximo,

        @NotNull(message = "El monitor es obligatorio")
        UUID monitorId

) {

    public static Actividad toEntity(CrearActividadRequest request, Monitor monitor) {
        return Actividad.builder()
                .nombre(request.nombre().trim())
                .fechaHora(request.fechaHora())
                .duracionMinutos(request.duracionMinutos())
                .sala(request.sala().trim())
                .aforoMaximo(request.aforoMaximo())
                .monitor(monitor)
                .build();
    }
}
