package es.safareyes.fitzone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients(basePackages = "es.safareyes.fitzone.integracion.client")
public class FitZoneApplication {

    public static void main(String[] args) {
        SpringApplication.run(FitZoneApplication.class, args);
    }

}
