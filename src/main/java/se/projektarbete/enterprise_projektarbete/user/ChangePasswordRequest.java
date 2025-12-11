// ChangePasswordRequest
// Används när en användare vill byta lösenord

package se.projektarbete.enterprise_projektarbete.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequest {

    private String currentPassword; // nuvarande lösenord
    private String newPassword;     // nytt lösenord
}
