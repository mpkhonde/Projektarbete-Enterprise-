// UserProfileDto
// Används för att skicka info om en användares profil

package se.projektarbete.enterprise_projektarbete.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class UserProfileDto {

    private Long id;           // användarens id
    private String username;   // användarnamn
    private String email;      // e-postadress
    private boolean enabled;   // om kontot är aktivt
    private List<String> roles; // lista med roller, t.ex. ["ROLE_USER"]

    // Gör om en User till en UserProfileDto
    public static UserProfileDto fromEntity(User user) {
        return UserProfileDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .roles(
                        user.getRoles().stream()
                                .map(Role::getName)
                                .toList()
                )
                .build();
    }
}
