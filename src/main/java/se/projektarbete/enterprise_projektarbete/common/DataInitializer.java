package se.projektarbete.enterprise_projektarbete.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.projektarbete.enterprise_projektarbete.user.Role;
import se.projektarbete.enterprise_projektarbete.user.RoleRepository;
import se.projektarbete.enterprise_projektarbete.user.User;
import se.projektarbete.enterprise_projektarbete.user.UserRepository;

import java.util.Set;

// ===============================
// Klass som fyller databasen med grunddata
// ===============================
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    // ===============================
    // Beroenden som behövs
    // ===============================
    private final RoleRepository roleRepository;     // här hämtar / sparar vi roller
    private final UserRepository userRepository;     // här hämtar / sparar vi användare
    private final PasswordEncoder passwordEncoder;   // används för att kryptera lösenord

    // ==================================================
    // Körs automatiskt vid start av projektet
    // ==================================================
    /*
     * Den här metoden körs en gång varje gång programmet startar.
     * Tanken är att säkerställa att systemet alltid har:
     *  - ROLE_USER
     *  - ROLE_ADMIN
     *  - en admin-användare
     *
     * Om något saknas så skapas det här.
     * Detta gör att systemet fungerar även i en tom databas.
     */
    @Override
    @Transactional
    public void run(String... args) {

        log.info(">>> Kör DataInitializer...");

        // ==================================================
        // Skapa ROLE_USER om den inte finns
        // ==================================================
        Role roleUser = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    // orElseGet körs bara om rollen inte finns
                    log.info(">>> Skapar ROLE_USER...");
                    return roleRepository.save(
                            Role.builder()
                                    .name("ROLE_USER")
                                    .build()
                    );
                });

        // ==================================================
        // Skapa ROLE_ADMIN om den inte finns
        // ==================================================
        Role roleAdmin = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> {
                    log.info(">>> Skapar ROLE_ADMIN...");
                    return roleRepository.save(
                            Role.builder()
                                    .name("ROLE_ADMIN")
                                    .build()
                    );
                });

        // ==================================================
        // Kontrollera om admin-användaren finns
        // ==================================================
        /*
         * Här kollar vi om det redan finns en användare
         * med användarnamnet "admin".
         *
         * Om den finns -> gör ingenting.
         * Om den inte finns -> skapa en ny admin-användare.
         */
        if (!userRepository.existsByUsername("admin")) {

            // Bygger upp en ny användare VIKTIGT:
            // - enabled = true betyder att admin är aktiv direkt
            // - roller innehåller både ROLE_USER och ROLE_ADMIN
            User admin = User.builder()
                    .username("admin")
                    .email("admin@local")      // enkel mailadress för lokal utveckling
                    .password(passwordEncoder.encode("admin")) // lösenord krypteras
                    .enabled(true)
                    .roles(Set.of(roleUser, roleAdmin))
                    .build();

            // Spara admin-användaren i databasen
            userRepository.save(admin);

            log.info(">>> Skapade admin-användare.");
        } else {
            log.info(">>> Admin-användare finns redan, hoppar över skapande.");
        }

        /*
         * Efter att denna metod körts är systemet redo med:
         *  - standardroller
         *  - en fungerande admin-inloggning
         *
         * Detta gör utvecklingen enklare eftersom man alltid har
         * något att logga in med, och rollerna finns redo för att
         * tilldela nya användare.
         */
    }
}
