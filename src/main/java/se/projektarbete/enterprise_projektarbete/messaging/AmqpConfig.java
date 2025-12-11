package se.projektarbete.enterprise_projektarbete.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * ===============================
 * Konfiguration för RabbitMQ i projektet
 * ===============================
 *
 * Denna klass skapar de delar som behövs för att kunna:
 *  - Skicka meddelanden till RabbitMQ
 *  - Ta emot meddelanden från RabbitMQ
 *  - Omvandla objekt till JSON när de skickas
 *  - Omvandla JSON tillbaka till objekt när de tas emot
 *
 * Detta gör att olika delar av systemet kan prata med varandra
 * utan att de ligger i samma projekt. I det här fallet används
 * RabbitMQ för att skicka ett meddelande när en ny användare
 * registreras.
 *
 * Klassen är markerad med @Configuration vilket betyder
 * att Spring plockar upp dessa metoder som beans som andra klasser
 * sedan kan använda automatiskt.
 */
@Configuration
public class AmqpConfig {

    // ===============================
    // Namn på kön där nya användare skickas
    // ===============================
    /*
     * Kön är som en kö i RabbitMQ där meddelanden läggs.
     * När backend skickar en UserRegisteredEvent så hamnar
     * detta meddelande i just denna kö.
     *
     * Microservice B lyssnar på samma kö och kan då reagera
     * genom t.ex. att skicka ett välkomstmejl.
     */
    public static final String USER_REGISTERED_QUEUE = "user.registered";

    // ===============================
    // Skapar själva kön
    // ===============================
    /*
     * return new Queue(USER_REGISTERED_QUEUE, true)
     *
     * Detta betyder:
     *  - Första argumentet är namnet på kön
     *  - Andra argumentet (true) betyder att kön är durable
     *    -> den försvinner inte om RabbitMQ startas om.
     *
     * durable köer är vanliga när man vill vara säker på att
     * inga viktiga meddelanden tappas bort.
     */
    @Bean
    public Queue userRegisteredQueue() {
        return new Queue(USER_REGISTERED_QUEUE, true);
    }

    // ===============================
    // Konverterare för JSON
    // ===============================
    /*
     * RabbitMQ skickar raw meddelanden. För att göra det enkelt
     * använder vi JSON när vi skickar objekt. Här görs omvandlingen:
     *
     *  - När vi skickar objekt -> blir JSON
     *  - När vi tar emot JSON -> blir objekt
     *
     * Detta gör allt mycket enklare, eftersom vi inte behöver
     * hantera byte-arrayer manuellt.
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ===============================
    // RabbitTemplate (för att skicka meddelanden)
    // ===============================
    /*
     * RabbitTemplate är klassen vi använder när vi själva vill
     * skicka ett meddelande till RabbitMQ. Detta används t.ex.
     * av UserEventPublisher.
     *
     * Vi kopplar in:
     *  - ConnectionFactory -> anslutning till RabbitMQ
     *  - MessageConverter -> så skickas JSON automatiskt
     */
    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter
    ) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    // ===============================
    // Factory för att lyssna på meddelanden
    // ===============================
    /*
     * Detta behövs för @RabbitListener, dvs när vi vill
     * att en metod i en klass ska köras automatiskt så fort
     * ett meddelande hamnar i en specifik kö.
     *
     * Factoryn används av Spring för att skapa lyssnar-behållare.
     *
     * Även här kopplas JSON-konverteraren in, så att mottagna
     * meddelanden direkt kan omvandlas till Java-objekt.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter
    ) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        // Kopplar in anslutningen till RabbitMQ
        factory.setConnectionFactory(connectionFactory);

        // Gör så att meddelanden alltid behandlas som JSON
        factory.setMessageConverter(messageConverter);

        /*
         * Här skulle man även kunna lägga in fler inställningar,
         * som hur många trådar som ska lyssna samtidigt, timeout-värden osv.
         *
         * Men för ett vanligt projekt behövs inte mer än detta.
         */

        return factory;
    }
}
