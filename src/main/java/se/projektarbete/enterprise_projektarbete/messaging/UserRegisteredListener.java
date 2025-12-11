package se.projektarbete.enterprise_projektarbete.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserRegisteredListener {

    // Lyssnar på kön USER_REGISTERED_QUEUE
    // Körs varje gång ett nytt meddelande kommer in

    @RabbitListener(queues = AmqpConfig.USER_REGISTERED_QUEUE)
    public void handle(UserRegisteredMessage msg) {

        // Här skulle man egentligen skicka ett mail
        log.info(
                "User registered: id={}, username={}, email={}",
                msg.getId(),
                msg.getUsername(),
                msg.getEmail()
        );
    }
}
