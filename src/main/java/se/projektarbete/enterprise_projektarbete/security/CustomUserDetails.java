package se.projektarbete.enterprise_projektarbete.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import se.projektarbete.enterprise_projektarbete.user.Role;
import se.projektarbete.enterprise_projektarbete.user.User;

import java.util.Collection;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final User user;

    // Hämtar roller för användaren (t.ex. ROLE_USER)

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .map(Role::getName)        // tar fram namnet på rollen
                .map(r -> (GrantedAuthority) () -> r) // gör om till GrantedAuthority
                .collect(Collectors.toSet());
    }

    // Lösenord från User

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // Användarnamn från User

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    // Dessa värden används inte i detta projekt,
    // så de är alltid true

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }

    // Returnerar om användaren är aktiv

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    // Hämtar den riktiga User-objektet

    public User getUser() {
        return user;
    }
}
