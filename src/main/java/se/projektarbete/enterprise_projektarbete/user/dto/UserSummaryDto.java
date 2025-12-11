// ===============================
// UserSummaryDto
// Enkel sammanfattning av en användare för admin-sidor
// ===============================

package se.projektarbete.enterprise_projektarbete.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@Getter
@AllArgsConstructor
public class UserSummaryDto {

    // Unikt ID för användaren
    private Long id;

    // Användarnamnet
    private String username;

    // Användarens e-post
    private String email;

    // Om kontot är aktiverat eller ej
    private boolean enabled;

    // Lista med roller som t.ex. ROLE_USER eller ROLE_ADMIN
    private Set<String> roles;
}
