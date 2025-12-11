// VerificationToken
// Lagrar en token som används för att aktivera ett konto

package se.projektarbete.enterprise_projektarbete.security;

import jakarta.persistence.*;
import lombok.*;
import se.projektarbete.enterprise_projektarbete.user.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Själva token-strängen (den som skickas i länken)
    @Column(nullable = false, unique = true, length = 100)
    private String token;

    // När token slutar gälla
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // Om token redan har använts
    @Column(nullable = false)
    private boolean used;

    // Vem token tillhör (kopplad till en användare)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
