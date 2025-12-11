// Role
// En roll som en användare kan ha ex: ROLE_USER

package se.projektarbete.enterprise_projektarbete.user;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "role")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;       // rollens id

    @Column(unique = true, nullable = false)
    private String name;   // Namn på rollen, t.ex. "ROLE_USER"
}
