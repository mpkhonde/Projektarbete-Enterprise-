// ===============================
// RegisterRequest
// DTO som tar emot data vid registrering
// ===============================

package se.projektarbete.enterprise_projektarbete.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    // Användarnamn som användaren skriver in
    private String username;

    // E-postadress som skickas in vid registrering
    private String email;

    // Lösenord som senare krypteras och sparas
    private String password;
}
