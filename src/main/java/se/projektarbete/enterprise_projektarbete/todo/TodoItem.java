// TodoItem
// En todo-post som sparas i databasen
// --------------------------------------------------------

package se.projektarbete.enterprise_projektarbete.todo;

import jakarta.persistence.*;
import lombok.*;
import se.projektarbete.enterprise_projektarbete.user.User;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TodoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;               // id för todo

    private String title;          // titel på todo

    private String description;    // beskrivning (valfri)

    private boolean done;          // om den är klar eller inte

    private LocalDateTime createdAt; // när den skapades

    // Vem som äger todo-posten (måste finnas)
    @ManyToOne(optional = false)
    private User owner;
}
