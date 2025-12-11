// PermissionService
// Kollar om en användare får komma åt en viss todo-post

package se.projektarbete.enterprise_projektarbete.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import se.projektarbete.enterprise_projektarbete.todo.TodoItem;
import se.projektarbete.enterprise_projektarbete.todo.TodoRepository;
import se.projektarbete.enterprise_projektarbete.user.User;
import se.projektarbete.enterprise_projektarbete.user.UserRepository;

@Service("permissionService")
@RequiredArgsConstructor
public class PermissionService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    // Kollar om inloggad användare får komma åt en todo
    //
    // Regler:
    // - Admin får alltid komma åt
    // - Vanlig användare får bara sina egna todos

    public boolean canAccessTodo(Long todoId, Authentication authentication) {

        // Ingen användare → ingen åtkomst
        if (!isAuthenticated(authentication)) {
            return false;
        }

        // Admin → alltid okej
        if (isAdmin(authentication)) {
            return true;
        }

        // Hämta nuvarande användare
        User currentUser = getCurrentUser(authentication);
        if (currentUser == null) {
            return false;
        }

        // Hämta todo och kolla om den finns och om ägaren stämmer
        TodoItem todo = todoRepository.findById(todoId).orElse(null);
        if (todo == null || todo.getOwner() == null) {
            return false;
        }

        return todo.getOwner().getId().equals(currentUser.getId());
    }

    // Hjälpmetoder

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated();
    }

    private boolean isAdmin(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    // Hämtar användaren baserat på username i Authentication
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username).orElse(null);
    }
}
