package se.projektarbete.enterprise_projektarbete.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    // användarnamn som skickas in vid login
    private String username;

    // lösenord som skickas in vid login
    private String password;
}
