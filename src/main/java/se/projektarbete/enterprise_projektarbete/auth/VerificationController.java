package se.projektarbete.enterprise_projektarbete.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.projektarbete.enterprise_projektarbete.security.VerificationService;

// ===============================
// Kontroller för verifiering av konto
// ===============================
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class VerificationController {

    // ===============================
    // Beroenden
    // ===============================
    // Denna klass används för att kolla/verifiera token
    private final VerificationService verificationService;

    // ===============================
    // Verifiera ett konto via token
    // ===============================
    /*
     * Den här metoden anropas när användaren klickar på
     * en länk i ett mejl, till exempel:
     *
     *    GET /api/auth/verify?token=abcd-1234
     *
     * Token finns då som en query-parameter i URL:en.
     * Vi skickar token vidare till VerificationService,
     * som sköter själva logiken (kolla om token finns,
     * inte har gått ut, osv).
     *
     * Om allt går bra -> kontot aktiveras.
     * Om något är fel -> vi skickar tillbaka ett felmeddelande.
     */
    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam("token") String token) {

        try {
            // Försöker verifiera token
            verificationService.verifyToken(token);

            // Om inget fel kastas här så betyder det att allt gick bra
            return ResponseEntity.ok("Ditt konto har verifierats och aktiverats.");
        }
        // ===============================
        // Fångar olika sorters fel
        // ===============================

        // Om det är något fel med själva token (t.ex. ogiltigt format)
        catch (IllegalArgumentException e) {
            // Skickar tillbaka felmeddelande som svar
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        // Om token inte kan användas (t.ex. redan använd eller utgången)
        catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
