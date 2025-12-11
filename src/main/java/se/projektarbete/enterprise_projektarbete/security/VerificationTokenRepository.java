// VerificationTokenRepository
// Hämtar och tar bort verifieringstokens i databasen

package se.projektarbete.enterprise_projektarbete.security;

import org.springframework.data.jpa.repository.JpaRepository;
import se.projektarbete.enterprise_projektarbete.user.User;

import java.util.Optional;

public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    // Hitta token baserat på själva token-strängen
    Optional<VerificationToken> findByToken(String token);

    // Rensa bort tokens som gått ut
    long deleteByExpiresAtBefore(java.time.LocalDateTime time);

    // Ta bort alla tokens för en viss användare
    long deleteByUser(User user);
}
