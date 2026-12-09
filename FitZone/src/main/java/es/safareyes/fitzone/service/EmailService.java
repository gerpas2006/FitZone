package es.safareyes.fitzone.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envío de correos de la aplicación.
 * La configuración del servidor SMTP está en application.properties (spring.mail.*).
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    /** Remitente: la misma cuenta con la que se autentica en el servidor SMTP. */
    @Value("${spring.mail.username:}")
    private String remitente;

    /**
     * Envía al socio recién registrado su usuario y su contraseña aleatoria.
     *
     * Lanza MailException si el correo no se puede enviar
     * (servidor caído, credenciales SMTP incorrectas o sin configurar…).
     */
    public void enviarCredenciales(
            String email,
            String nombre,
            String username,
            String password
    ) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("Bienvenido a FitZone - Tus datos de acceso");
        mensaje.setText("""
                Hola %s,

                Te damos la bienvenida a FitZone. Ya puedes entrar en tu zona de socio con estos datos:

                    Usuario:    %s
                    Contraseña: %s

                Por seguridad, no compartas esta contraseña con nadie.

                Un saludo,
                El equipo de FitZone
                """.formatted(nombre, username, password));

        mailSender.send(mensaje);
    }

    /**
     * Envía al socio la nueva contraseña generada al recuperar la contraseña.
     *
     * Lanza MailException si el correo no se puede enviar.
     */
    public void enviarNuevaPassword(
            String email,
            String nombre,
            String username,
            String password
    ) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("FitZone - Tu nueva contraseña");
        mensaje.setText("""
                Hola %s,

                Hemos recibido una solicitud para recuperar tu contraseña. Estos son tus nuevos datos de acceso:

                    Usuario:    %s
                    Contraseña: %s

                Tu contraseña anterior ya no es válida. Si no has sido tú quien lo ha solicitado,
                avisa en recepción.

                Un saludo,
                El equipo de FitZone
                """.formatted(nombre, username, password));

        mailSender.send(mensaje);
    }
}
