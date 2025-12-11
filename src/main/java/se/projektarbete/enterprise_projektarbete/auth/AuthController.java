package se.projektarbete.enterprise_projektarbete.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import se.projektarbete.enterprise_projektarbete.messaging.UserEventPublisher;
import se.projektarbete.enterprise_projektarbete.messaging.UserRegisteredEvent;
import se.projektarbete.enterprise_projektarbete.security.JwtService;
import se.projektarbete.enterprise_projektarbete.user.Role;
import se.projektarbete.enterprise_projektarbete.user.RoleRepository;
import se.projektarbete.enterprise_projektarbete.user.User;
import se.projektarbete.enterprise_projektarbete.user.UserRepository;
import se.projektarbete.enterprise_projektarbete.user.dto.RegisterRequest;

import java.util.List;
import java.util.Map;
import java.util.Set;

// ===============================
// Kontroller för inloggning och registrering
// ===============================
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    // ===============================
    // Saker som klassen behöver
    // (Spring skickar in dessa automatiskt)
    // ===============================
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserEventPublisher userEventPublisher; // skickar meddelande när ny användare skapas

    // ==================================================
    // REGISTER – skapa nytt konto
    // ==================================================

    /*
     * POST /api/auth/register
     * Används när en ny användare vill skapa konto.
     *
     * Request-body kommer in som ett RegisterRequest-objekt.
     * @Valid gör att vi kan ha enkla regler i RegisterRequest
     * (t.ex. att fält inte får vara tomma).
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        // -------------------------------
        // 1. Kolla om användarnamnet redan finns
        // -------------------------------
        if (userRepository.existsByUsername(request.getUsername())) {
            // Om det redan finns, skicka tillbaka felmeddelande
            return ResponseEntity
                    .badRequest()
                    .body("Username already taken");
        }

        // -------------------------------
        // 2. Kolla om e-post redan finns
        // -------------------------------
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Email already taken");
        }

        // -------------------------------
        // 3. Hämta standardrollen för nya användare
        //    (ROLE_USER betyder vanlig användare)
        // -------------------------------
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found in DB"));

        // -------------------------------
        // 4. Skapa användaren utifrån det som skickats in
        // -------------------------------
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                // Lösenordet sparas inte som vanlig text
                // utan krypteras med passwordEncoder
                .password(passwordEncoder.encode(request.getPassword()))
                // Nya konton är avstängda tills en admin godkänner
                .enabled(false)
                // Ger användaren rollen ROLE_USER
                .roles(Set.of(userRole))
                .build();

        // -------------------------------
        // 5. Spara användaren i databasen
        // -------------------------------
        user = userRepository.save(user);

        // -------------------------------
        // 6. Skicka ett meddelande om att en ny användare har registrerat sig
        //    Detta går till RabbitMQ (en annan del av systemet)
        // -------------------------------
        userEventPublisher.sendUserRegistered(
                new UserRegisteredEvent(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail()
                )
        );

        // -------------------------------
        // 7. Svar tillbaka till frontend
        // -------------------------------
        return ResponseEntity.ok("User registered, waiting for admin activation");
    }

    // ==================================================
    // LOGIN – logga in och få tillbaka en token
    // ==================================================

    /*
     * POST /api/auth/login
     * Används när en användare vill logga in.
     *
     * Skickar in användarnamn + lösenord.
     * Om det stämmer skickar vi tillbaka en JWT-token
     * och en lista med roller, t.ex. ROLE_USER eller ROLE_ADMIN.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        // -------------------------------
        // 1. Kolla användarnamn och lösenord
        //    AuthenticationManager sköter jämförelsen åt oss.
        // -------------------------------
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // -------------------------------
        // 2. Hämta den användare som nu är inloggad
        //    (principal = den som är inloggad)
        // -------------------------------
        UserDetails principal = (UserDetails) auth.getPrincipal();

        // -------------------------------
        // 3. Skapa en JWT-token baserat på användaren
        //    Denna token kan sedan skickas med i anrop
        //    från frontend, t.ex. i Authorization-headern.
        // -------------------------------
        String token = jwtService.generateToken(principal);

        // -------------------------------
        // 4. Plocka ut rollerna för användaren
        //    -> gör om authorities till en lista med namn på roller
        // -------------------------------
        List<String> roles = principal.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toList();

        // -------------------------------
        // 5. Skicka tillbaka token + roller som JSON
        //    Frontend kan spara detta i localStorage.
        // -------------------------------
        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "roles", roles
                )
        );
    }
}
