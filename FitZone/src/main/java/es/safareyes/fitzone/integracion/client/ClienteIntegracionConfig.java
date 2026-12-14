package es.safareyes.fitzone.integracion.client;

import es.safareyes.fitzone.integracion.security.ApiKeyFilter;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/**
 * SIN @Configuration a propósito: si la anotáramos, sus beans se convertirían
 * en la configuración por defecto de TODOS los clientes Feign. Sin la anotación,
 * solo se aplica donde la nombramos con configuration = ClienteIntegracionConfig.class.
 */
public class ClienteIntegracionConfig {

    @Bean
    RequestInterceptor apiKeyInterceptor(
            @Value("${safareyes.parkcontrol.api-key}") String clave) {
        return plantilla -> plantilla.header(ApiKeyFilter.CABECERA, clave);
    }

    @Bean
    ErrorDecoder integracionErrorDecoder() {
        return new IntegracionErrorDecoder();
    }
}
