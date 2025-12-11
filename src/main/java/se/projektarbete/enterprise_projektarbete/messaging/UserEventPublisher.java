package se.projektarbete.enterprise_projektarbete.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Skickar ett UserRegisteredEvent till RabbitMQ-kön "user.registered".
     */
    public void sendUserRegistered(UserRegisteredEvent event) {

        // exchange = "" (default exchange)
        // routingKey = queue name ("user.registered")
        rabbitTemplate.convertAndSend("user.registered", event);
    }
}
