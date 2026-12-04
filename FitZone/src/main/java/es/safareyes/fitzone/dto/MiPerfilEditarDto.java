package es.safareyes.fitzone.dto;

import es.safareyes.fitzone.validation.MatriculaValida;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Datos que el socio que ha iniciado sesión puede cambiar de su propio perfil.
 *
 * No incluye el DNI ni el plan: esos datos solo los cambian recepción o el administrador.
 */
public record MiPerfilEditarDto(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        String apellidos,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(
                regexp = "^[0-9]{9}$",
                message = "El teléfono debe tener 9 dígitos"
        )
        String telefono,

        @MatriculaValida(
                message = "La matrícula no tiene un formato válido"
        )
        String matricula
) {
}
