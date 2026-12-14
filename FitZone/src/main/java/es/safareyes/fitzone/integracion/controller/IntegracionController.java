package es.safareyes.fitzone.integracion.controller;

import es.safareyes.fitzone.integracion.dto.EstadoSocioResponse;
import es.safareyes.fitzone.integracion.service.SocioIntegracionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lo que FitZone OFRECE a las demás APIs del complejo.
 * Protegido por el ApiKeyFilter (cabecera X-API-KEY) en la cadena @Order(1).
 */
@RestController
@RequestMapping("/api/v1/integracion")
@RequiredArgsConstructor
public class IntegracionController {

    private final SocioIntegracionService socioIntegracionService;

    @GetMapping("/socios/{dni}/estado")
    public EstadoSocioResponse estado(@PathVariable("dni") String dni) {
        return socioIntegracionService.consultarEstado(dni);
    }
}
