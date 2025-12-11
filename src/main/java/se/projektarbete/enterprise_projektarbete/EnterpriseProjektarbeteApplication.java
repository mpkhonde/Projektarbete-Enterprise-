// EnterpriseProjektarbeteApplication
// Startar hela Spring Boot-applikationen

package se.projektarbete.enterprise_projektarbete;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Slår på stöd för RabbitMQ-lyssnare
@EnableRabbit

@SpringBootApplication
public class EnterpriseProjektarbeteApplication {

    // Programmet startar här
       public static void main(String[] args) {
        SpringApplication.run(EnterpriseProjektarbeteApplication.class, args);
    }
}
