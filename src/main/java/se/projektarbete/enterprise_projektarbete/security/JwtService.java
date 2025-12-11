// JwtService
// Skapar och läser JWT-token samt kontrollerar om den är giltig


package se.projektarbete.enterprise_projektarbete.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService {

    // Hemlig nyckel för att signera token (bör bytas i riktiga system)
    private static final String SECRET =
            "superhemlignyckelsuperhemlignyckelsuperhemlig123";

    // Gör om strängen ovan till en SecretKey

    private SecretKey getSigningKey() {
        byte[] keyBytes = SECRET.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    //            LÄSA UT DATA FRÅN TOKEN

    // Hämtar användarnamnet som ligger i token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Allmän metod för att plocka ut valfri claim
    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    // Hämtar alla claims (payload) från token
    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()               // bygger parser
                .verifyWith(getSigningKey()) // signeringsnyckel
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    //                 TOKEN-VALIDERING

    // Kollar att token tillhör rätt användare och inte har gått ut
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // Kollar om token gått ut
    public boolean isTokenExpired(String token) {
        Date exp = extractClaim(token, Claims::getExpiration);
        return exp.before(new Date());
    }

    //                 SKAPA TOKEN

    public String generateToken(UserDetails userDetails) {

        // plocka ut roller, t.ex. "ROLE_ADMIN"
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // claims = extra data i token
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", roles); // frontend läser detta som payload.role

        return createToken(claims, userDetails.getUsername());
    }

    // Skapar själva token med claims + utgångstid
    private String createToken(Map<String, Object> claims, String subject) {

        Date now = new Date();
        Date exp = new Date(now.getTime() + 1000 * 60 * 60); // 1 timme

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(exp)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }
}
