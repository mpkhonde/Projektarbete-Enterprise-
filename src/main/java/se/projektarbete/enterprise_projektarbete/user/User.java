// User
// Representerar en användare i systemet

package se.projektarbete.enterprise_projektarbete.user;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")   // "user" är reserverat ord i Postgres
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;      // användarens id

    @Column(unique = true, nullable = false)
    private String username; // användarnamn

    @Column(unique = true, nullable = false)
    private String email;    // e-postadress

    @Column(nullable = false)
    private String password; // hashat lösenord

    // default = false om inget anges
    @Builder.Default
    private boolean enabled = false; // om kontot är aktivt

    // vilka roller användaren har (t.ex. ROLE_USER, ROLE_ADMIN)
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

}
