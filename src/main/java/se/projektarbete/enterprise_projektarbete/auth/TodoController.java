package se.projektarbete.enterprise_projektarbete.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import se.projektarbete.enterprise_projektarbete.todo.TodoDto;
import se.projektarbete.enterprise_projektarbete.todo.TodoItem;
import se.projektarbete.enterprise_projektarbete.todo.TodoRepository;
import se.projektarbete.enterprise_projektarbete.user.User;
import se.projektarbete.enterprise_projektarbete.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

// ===============================
// Kontroller för todo-listor
// ===============================
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@CrossOrigin
public class TodoController {

    // ===============================
    // Beroenden
    // ===============================
    // Används för att prata med databasen för todos
    private final TodoRepository todoRepository;

    // Används för att hämta användare
    private final UserRepository userRepository;

    // ==================================================
    // Hämta todos för den inloggade användaren
    // GET /api/todos
    // ==================================================
    /*
     * Den här metoden hämtar bara todos
     * som tillhör den som är inloggad just nu.
     *
     * Spring skickar in ett Authentication-objekt
     * där vi kan läsa ut användarnamnet.
     */
    @GetMapping
    public List<TodoDto> myTodos(Authentication authentication) {

        // Hämta användarnamnet från inloggningen
        String username = authentication.getName();

        // Hämta todos som har denna användare som ägare
        // Gör sedan om varje TodoItem -> TodoDto
        return todoRepository.findByOwnerUsername(username)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ==================================================
    // ADMIN: Hämta alla todos i systemet
    // GET /api/todos/all
    // ==================================================
    /*
     * Den här metoden får bara användas av admin.
     * @PreAuthorize kollar att användaren har rollen ADMIN.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<TodoDto> allTodos() {

        // Hämta alla todos i databasen
        // och gör om dem till TodoDto
        return todoRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ==================================================
    // Skapa en ny todo för den inloggade användaren
    // POST /api/todos
    // ==================================================
    /*
     * Frontend skickar in ett TodoDto-objekt i body.
     * Vi skapar ett nytt TodoItem i databasen
     * som kopplas till den inloggade användaren.
     */
    @PostMapping
    public TodoDto create(
            @Valid @RequestBody TodoDto dto,
            Authentication authentication
    ) {
        // Hämta användaren som är inloggad
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow();

        // Bygg upp ett nytt TodoItem-objekt
        TodoItem item = TodoItem.builder()
                .title(dto.title())             // titel från dto
                .description(dto.description()) // beskrivning från dto
                .done(false)                    // nya todos är inte klara
                .createdAt(LocalDateTime.now()) // tidpunkt när den skapades
                .owner(user)                    // koppla till inloggad användare
                .build();

        // Spara i databasen och gör om till dto
        return toDto(todoRepository.save(item));
    }

    // ==================================================
    // Byt status på todo (klar / inte klar)
    // PUT /api/todos/{id}/toggle
    // ==================================================
    /*
     * Den här metoden vänder på statusen:
     * - om done = false -> blir true
     * - om done = true  -> blir false
     *
     * @PreAuthorize ser till att bara ägaren
     * eller en admin får ändra den här todo:n.
     * Detta görs via permissionService.
     */
    @PutMapping("/{id}/toggle")
    @PreAuthorize("@permissionService.canAccessTodo(#id, authentication)")
    public TodoDto toggleDone(@PathVariable Long id, Authentication authentication) {

        // Leta upp todo i databasen
        TodoItem item = todoRepository.findById(id)
                .orElseThrow();

        // Vänd värdet: om klar -> inte klar, annars tvärtom
        item.setDone(!item.isDone());

        // Spara ändringen och skicka tillbaka dto
        return toDto(todoRepository.save(item));
    }

    // ==================================================
    // Ta bort todo
    // DELETE /api/todos/{id}
    // ==================================================
    /*
     * Den här metoden tar bort en todo från databasen.
     *
     * Även här kollar @PreAuthorize via permissionService
     * så att bara ägaren eller admin får ta bort.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.canAccessTodo(#id, authentication)")
    public void delete(@PathVariable Long id, Authentication authentication) {

        // Leta upp todo i databasen
        TodoItem item = todoRepository.findById(id)
                .orElseThrow();

        // Ta bort den
        todoRepository.delete(item);
    }

    // ==================================================
    // Hjälpmetod: gör om TodoItem till TodoDto
    // ==================================================
    /*
     * Den här metoden används flera gånger i klassen
     * så vi slipper upprepa samma kod.
     */
    private TodoDto toDto(TodoItem item) {
        return new TodoDto(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.isDone()
        );
    }
}
