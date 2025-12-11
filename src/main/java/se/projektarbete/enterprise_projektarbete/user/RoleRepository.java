// RoleRepository
// Hämtar roller från databasen

package se.projektarbete.enterprise_projektarbete.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    // Hämta roll baserat på namn, t.ex. "ROLE_USER"
    Optional<Role> findByName(String name);
}
