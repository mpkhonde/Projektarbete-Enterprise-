// UpdateProfileRequest
// Används när en användare vill uppdatera sin profil

package se.projektarbete.enterprise_projektarbete.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    private String email;  // nytt e-postvärde
    // Fler fält kan läggas till om man vill t.ex. displayName
}
