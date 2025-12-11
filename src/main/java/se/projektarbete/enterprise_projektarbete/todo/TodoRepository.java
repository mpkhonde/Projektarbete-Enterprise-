// TodoRepository
// Hämtar todo-poster från databasen

package se.projektarbete.enterprise_projektarbete.todo;

import org.springframework.data.jpa.repository.JpaRepository;
import se.projektarbete.enterprise_projektarbete.user.User;

import java.util.List;

public interface TodoRepository extends JpaRepository<TodoItem, Long> {

    // Hämta alla todos som tillhör en användare
    List<TodoItem> findByOwnerUsername(String username);

    // Ta bort alla todos för en viss användare
    void deleteByOwner(User owner);
}
