package es.safareyes.fitzone.segurity;

import es.safareyes.fitzone.integracion.security.ApiKeyFilter;
import es.safareyes.fitzone.model.Rol;
import es.safareyes.fitzone.model.Usuario;
import es.safareyes.fitzone.repository.UsuarioRepository;
import es.safareyes.fitzone.segurity.error.JwtAccessDeniedHandler;
import es.safareyes.fitzone.segurity.error.JwtAuthenticationEntryPoint;
import es.safareyes.fitzone.segurity.jwt.JwtAuthenticationFilter;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthenticationFilter authenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    /**
     * ApiKeyFilter está anotado con @Component, así que Spring Boot lo registraría
     * también como filtro GLOBAL del servlet (para todas las rutas). Eso es un
     * problema: en rutas que NO son de integración se ejecutaría tras la cadena JWT
     * y, al no venir X-API-KEY, haría clearContext() borrando la autenticación del
     * socio (principal null -> NPE). Con esto desactivamos ese registro global;
     * el filtro se sigue usando solo dentro de la cadena de integración.
     */
    @Bean
    FilterRegistrationBean<ApiKeyFilter> apiKeyFilterRegistration(ApiKeyFilter filtro) {
        FilterRegistrationBean<ApiKeyFilter> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }

    /**
     * Cadena de INTEGRACIÓN (contrato entre APIs). Va la PRIMERA porque
     * FilterChainProxy se queda con la primera que encaja: /api/v1/integracion/**
     * también encajaría con /api/** y acabaría pidiendo un JWT. De lo más concreto
     * a lo más general. Se protege con la cabecera X-API-KEY, no con JWT.
     */
    @Bean
    @Order(1)
    SecurityFilterChain cadenaIntegracion(HttpSecurity http,
                                          ApiKeyFilter apiKeyFilter) throws Exception {
        return http
                .securityMatcher("/api/v1/integracion/**")
                .csrf(csrf -> csrf.disable())
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("INTEGRACION"))
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                // Clave que falta o no vale -> 401 (no 403), tanto si llega anónimo
                // como si la autorización lo rechaza. Es lo que pide el contrato.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) ->
                                res.sendError(401, "Falta la clave de API o no es válida"))
                        .accessDeniedHandler((req, res, e) ->
                                res.sendError(401, "Falta la clave de API o no es válida")))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .httpBasic(basic -> basic.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .cors(cors -> {
                    CorsConfiguration configuration = new CorsConfiguration();

                    configuration.setAllowedOrigins(
                            List.of("http://localhost:4200")
                    );
                    configuration.setAllowedMethods(
                            List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                    );
                    configuration.setAllowedHeaders(List.of("*"));
                    configuration.setAllowCredentials(true);

                    UrlBasedCorsConfigurationSource source =
                            new UrlBasedCorsConfigurationSource();

                    source.registerCorsConfiguration("/**", configuration);
                    cors.configurationSource(source);
                })
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Login y control de acceso sin autenticación
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/recuperar-password"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/actividad/disponibles",
                                "/api/v1/actividad/proximas",
                                "/api/v1/plan/lista/planes"
                        ).permitAll()


                        // Recepción o administrador crean socios y su usuario
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register/socio"
                        ).hasAnyRole("ADMIN", "RECEPCION")

                        // Solo el administrador crea usuarios internos
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register/usuario"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/socio/estado/**"
                        ).hasRole("ADMIN")

                        // Solo el administrador puede listar los usuarios
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/usuario/listar"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/acceso/entrada/**",
                                "/api/v1/acceso/salida/**"
                        ).hasAnyRole("ADMIN", "RECEPCION")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/socio/editar/**"
                        ).hasAnyRole("ADMIN", "RECEPCION")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/cuota/pagar/**"
                        ).hasAnyRole("ADMIN", "RECEPCION")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/cuota/informes/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/cuota/todas-las-cuotas",
                                "/api/v1/acceso/dentro",
                                "/api/v1/socio/listar",
                                "/api/v1/acceso/reciente",
                                "/api/v1/cuota/buscar/**",
                                "/api/v1/socio/cuotas/pendientes"
                        ).hasAnyRole("ADMIN", "RECEPCION")

                        // El socio edita sus propios datos (se identifica por el token)
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/socio/mi-perfil"
                        ).hasRole("SOCIO")

                        // SOCIO solo puede ver lo suyo (se comprueba en SocioService)
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/socio/mi-perfil",
                                "/api/v1/socio/buscar/id/**",
                                "/api/v1/socio/cuotas/*"
                        ).hasAnyRole("ADMIN", "RECEPCION", "SOCIO")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/cuota/generar"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/acceso/contar/aforo"
                        ).hasAnyRole("ADMIN", "RECEPCION")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/reserva/reservar",
                                "/api/v1/reserva/mis-reservas"
                        ).hasRole("SOCIO")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/reserva/mis-reservas"
                        ).hasRole("SOCIO")

                        // Cancelar (borrar) una reserva propia
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/reserva/*"
                        ).hasRole("SOCIO")

                        .requestMatchers("/api/v1/socio/**")
                        .hasAnyRole("ADMIN", "RECEPCION")

                        // Solo el administrador crea actividades
                        // (va antes de la regla general de /actividad/**)
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/actividad/crear"
                        ).hasRole("ADMIN")

                        .requestMatchers("/api/v1/actividad/**")
                        .hasAnyRole("ADMIN", "SOCIO")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        authenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService() {
        return username -> usuarioRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado: " + username
                        )
                );
    }

    @Bean
    AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationProvider authenticationProvider
    ) {
        return new ProviderManager(authenticationProvider);
    }
}