package se.projektarbete.enterprise_projektarbete.messaging;

/**
 * Event som skickas från Enterprise-appen till RabbitMQ.
 * MicroserviceB tar emot detta event och skickar e-post.
 */
public record UserRegisteredEvent(
        Long userId,     // id på användaren
        String username, // användarnamn
        String email     // e-postadress
) {
}
