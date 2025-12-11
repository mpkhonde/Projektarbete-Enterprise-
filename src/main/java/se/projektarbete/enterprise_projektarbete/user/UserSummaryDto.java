// UserSummaryDto
// Enkel sammanfattning av en användare (för admin-listor)

package se.projektarbete.enterprise_projektarbete.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class UserSummaryDto {

    private Long id;            // användarens id
    private String username;    // användarnamn
    private String email;       // e-postadress
    private boolean enabled;    // om kontot är aktivt
    private List<String> roles; // roller som användaren har

    // Gör om en User till en UserSummaryDto
    // (används i AdminController)
    public static UserSummaryDto fromEntity(User user) {
        return UserSummaryDto.builder()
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
