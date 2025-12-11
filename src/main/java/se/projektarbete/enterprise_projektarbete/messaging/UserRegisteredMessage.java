package se.projektarbete.enterprise_projektarbete.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisteredMessage {

    private Long id;         // användarens id
    private String username; // användarnamn
    private String email;    // e-postadress
}
