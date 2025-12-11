// VerificationService
// Verifierar en token och aktiverar användaren

package se.projektarbete.enterprise_projektarbete.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.projektarbete.enterprise_projektarbete.user.User;
import se.projektarbete.enterprise_projektarbete.security.VerificationToken;
import se.projektarbete.enterprise_projektarbete.security.VerificationTokenRepository;
import se.projektarbete.enterprise_projektarbete.user.UserRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    // Kollar token:
    // - finns inte → fel
    // - redan använd → fel
    // - utgången → fel
    // Om allt är okej → aktivera användare och markera token som använd

    @Transactional
    public void verifyToken(String tokenValue) {

        VerificationToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new IllegalArgumentException("Ogiltig verifikationstoken"));

        // token är redan använd
        if (token.isUsed()) {
            throw new IllegalStateException("Token har redan använts");
        }

        // token har gått ut
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Token har gått ut");
        }

        // Aktivera användaren
        User user = (User) token.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        // Markera token som använd
        token.setUsed(true);
        tokenRepository.save(token);
    }
}
