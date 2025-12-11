// ===============================
// AdminController
// Hanterar saker som bara admin får göra med användare
// ===============================

package se.projektarbete.enterprise_projektarbete.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import se.projektarbete.enterprise_projektarbete.security.VerificationTokenRepository;
import se.projektarbete.enterprise_projektarbete.todo.TodoRepository;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    // ===============================
    // Beroenden
    // ===============================
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TodoRepository todoRepository;
    private final VerificationTokenRepository verificationTokenRepository;

    // ===============================
    // Hämta alla användare
    // GET /api/admin/users
    // ===============================
    @GetMapping("/users")
    public List<UserSummaryDto> listUsers() {
        return userRepository.findAll().stream()
                .map(UserSummaryDto::fromEntity)
                .toList();
    }

    // ===============================
    // Aktivera en användare
    // POST /api/admin/users/{id}/enable
    // ===============================
    @PostMapping("/users/{id}/enable")
    public ResponseEntity<?> enableUser(@PathVariable Long id) {

        // Försöker hitta användaren
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Sätter enabled = true
        user.setEnabled(true);
        userRepository.save(user);

        return ResponseEntity.ok("User enabled");
    }

    // ===============================
    // Ta bort en användare (och allt som hör till)
    // DELETE /api/admin/users/{id}
    // ===============================
    @DeleteMapping("/users/{id}")
    @Transactional
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {

        // Hämta användaren, om den inte finns → 404
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // 1) Ta bort alla todos som ägs av användaren
        todoRepository.deleteByOwner(user);

        // 2) Ta bort verifieringstokens kopplade till användaren
        verificationTokenRepository.deleteByUser(user);

        // 3) Töm rollerna (kopplingar i user_roles-tabellen)
        user.getRoles().clear();
        userRepository.save(user);

        // 4) Ta bort själva användaren
        userRepository.delete(user);

        return ResponseEntity.ok("User deleted");
    }

    // ===============================
    // Ge en användare admin-roll
    // POST /api/admin/users/{id}/make-admin
    // ===============================
    @PostMapping("/users/{id}/make-admin")
    public ResponseEntity<?> makeAdmin(@PathVariable Long id) {

        // Hämta användaren
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Hämta admin-rollen
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));

        // Lägg till rollen om den inte redan finns
        Set<Role> roles = user.getRoles();
        if (!roles.contains(adminRole)) {
            roles.add(adminRole);
            user.setRoles(roles);
            userRepository.save(user);
        }

        return ResponseEntity.ok("User is now admin");
    }

    // ===============================
    // Ta bort admin-roll från användare
    // POST /api/admin/users/{id}/remove-admin
    // ===============================
    @PostMapping("/users/{id}/remove-admin")
    public ResponseEntity<?> removeAdmin(@PathVariable Long id) {

        // Hämta användaren
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Hämta admin-rollen
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));

        // Ta bort rollen om den finns
        Set<Role> roles = user.getRoles();
        if (roles.remove(adminRole)) {
            user.setRoles(roles);
            userRepository.save(user);
        }

        return ResponseEntity.ok("Admin role removed");
    }
}
