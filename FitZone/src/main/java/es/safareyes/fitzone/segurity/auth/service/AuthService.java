package es.safareyes.fitzone.segurity.auth.service;

import es.safareyes.fitzone.segurity.password.GeneradorPassword;
import es.safareyes.fitzone.service.EmailService;
import org.springframework.mail.MailException;
import es.safareyes.fitzone.exception.ElementoNoEncontrado;
import es.safareyes.fitzone.model.Cuota;
import es.safareyes.fitzone.model.Estado;
import es.safareyes.fitzone.model.EstadoCuota;
import es.safareyes.fitzone.model.Plan;
import es.safareyes.fitzone.model.Rol;
import es.safareyes.fitzone.model.Socio;
import es.safareyes.fitzone.model.Usuario;
import es.safareyes.fitzone.repository.CuotaRepository;
import es.safareyes.fitzone.repository.PlanRepository;
import es.safareyes.fitzone.repository.SocioRepository;
import es.safareyes.fitzone.repository.UsuarioRepository;
import es.safareyes.fitzone.segurity.auth.dto.JwtUserResponse;
import es.safareyes.fitzone.segurity.auth.dto.LoginRequest;
import es.safareyes.fitzone.segurity.auth.dto.RecuperarPasswordRequest;
import es.safareyes.fitzone.segurity.auth.dto.RegisterSocioRequest;
import es.safareyes.fitzone.segurity.auth.dto.RegisterUsuarioRequest;
import es.safareyes.fitzone.segurity.jwt.JwtAccessTokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final SocioRepository socioRepository;
    private final CuotaRepository cuotaRepository;
    private final PlanRepository planRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtAccessTokenService jwtService;
    private final GeneradorPassword generadorPassword;
    private final EmailService emailService;

    /**
     * Registra un socio con su usuario y le genera la cuota del mes actual.
     *
     * La contraseña no la escribe recepción: se genera aleatoriamente y se envía
     * al email del socio. Si el correo no se puede enviar, se lanza una excepción y,
     * gracias a @Transactional, se deshace todo el registro (si no, el socio quedaría
     * creado con una contraseña que nadie conoce).
     */
    @Transactional
    public Usuario registerSocio(RegisterSocioRequest request) {
        validarUsernameDisponible(request.username());

        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado ningún plan con ese id"
                ));

        String dni = request.dni().trim().toUpperCase();
        String matricula = request.matricula() == null || request.matricula().isBlank()
                ? null
                : request.matricula().trim().toUpperCase();

        if (socioRepository.existsByDni(dni)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El DNI ya está registrado"
            );
        }

        if (socioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El email ya está registrado"
            );
        }

        if (matricula != null && socioRepository.existsByMatricula(matricula)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La matrícula ya está registrada"
            );
        }

        if (socioRepository.existsByTelefono(request.telefono())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El teléfono ya está registrado"
            );
        }

        Socio socio = Socio.builder()
                .dni(dni)
                .email(request.email())
                .telefono(request.telefono())
                .fechaAlta(LocalDate.now())
                .matricula(matricula)
                .estado(Estado.ACTIVO)
                .plan(plan)
                .build();

        // Se guarda el socio antes de crear la cuenta asociada.
        socioRepository.save(socio);

        // Contraseña aleatoria: en la base de datos solo se guarda cifrada
        String passwordGenerada = generadorPassword.generar();

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre())
                .apellidos(request.apellidos())
                .username(request.username())
                .password(passwordEncoder.encode(passwordGenerada))
                .rol(Rol.SOCIO)
                .socio(socio)
                .build();

        socio.setUsuario(usuario);

        Usuario usuarioRegistrado = usuarioRepository.save(usuario);

        YearMonth periodoActual = YearMonth.now();
        Cuota cuota = new Cuota();
        cuota.setMes(periodoActual.getMonthValue());
        cuota.setAnio(periodoActual.getYear());
        cuota.setImporte(plan.getPrecioMensual());
        cuota.setEstadoCuota(EstadoCuota.PENDIENTE);
        cuota.setSocio(socio);
        cuota.setPlan(plan);
        cuotaRepository.save(cuota);

        // Se envía la contraseña en claro al socio (es la única vez que se conoce)
        try {
            emailService.enviarCredenciales(
                    socio.getEmail(),
                    usuarioRegistrado.getNombre(),
                    usuarioRegistrado.getUsername(),
                    passwordGenerada
            );
        } catch (MailException e) {
            // La excepción hace rollback de la transacción: el socio no se guarda
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se ha podido enviar el correo con la contraseña, el socio no se ha registrado. "
                            + "Revisa el email o la configuración del correo e inténtalo de nuevo."
            );
        }

        return usuarioRegistrado;
    }

    @Transactional
    public Usuario registerUsuario(RegisterUsuarioRequest request) {
        validarUsernameDisponible(request.username());

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre())
                .apellidos(request.apellidos())
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .rol(Rol.RECEPCION)
                .build();

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public JwtUserResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        Usuario user = usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No se ha encontrado el usuario"
                ));

        String token = jwtService.generateAccessToken(
                user.getId().toString()
        );

        return JwtUserResponse.builder()
                .username(user.getUsername())
                .roles(user.getRol())
                .token(token)
                .build();
    }

    /**
     * Recupera la contraseña de un socio a partir de su email.
     *
     * Comprueba que el email existe, genera una contraseña aleatoria nueva, la guarda
     * cifrada y se la envía por correo. Si el correo no se puede enviar, se hace rollback
     * y el socio conserva su contraseña anterior.
     */
    @Transactional
    public void recuperarPassword(RecuperarPasswordRequest request) {
        Socio socio = socioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ElementoNoEncontrado(
                        "No existe ningún socio registrado con ese email"
                ));

        Usuario usuario = socio.getUsuario();
        if (usuario == null) {
            throw new ElementoNoEncontrado(
                    "El socio con ese email no tiene un usuario asociado"
            );
        }

        String passwordGenerada = generadorPassword.generar();
        usuario.setPassword(passwordEncoder.encode(passwordGenerada));
        usuarioRepository.save(usuario);

        try {
            emailService.enviarNuevaPassword(
                    socio.getEmail(),
                    usuario.getNombre(),
                    usuario.getUsername(),
                    passwordGenerada
            );
        } catch (MailException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se ha podido enviar el correo con la nueva contraseña. Inténtalo de nuevo más tarde."
            );
        }
    }

    private void validarUsernameDisponible(String username) {
        if (usuarioRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El nombre de usuario ya existe"
            );
        }
    }
}