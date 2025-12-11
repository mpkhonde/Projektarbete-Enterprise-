// UserRegisteredEvent
// Enkel datastruktur för info om en ny användare

package se.projektarbete.enterprise_projektarbete.user;

public record UserRegisteredEvent(
        Long userId,     // id på användaren
        String username, // användarnamn
        String email     // e-postadress
) {}
