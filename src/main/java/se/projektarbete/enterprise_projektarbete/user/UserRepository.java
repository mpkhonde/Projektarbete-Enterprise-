// UserRepository
// Hämtar och kontrollerar användare i databasen

package se.projektarbete.enterprise_projektarbete.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Hitta användare baserat på användarnamn
    Optional<User> findByUsername(String username);

    // Kolla om användarnamn redan finns
    boolean existsByUsername(String username);

    // Kolla om e-post redan finns
    boolean existsByEmail(String email);
}
