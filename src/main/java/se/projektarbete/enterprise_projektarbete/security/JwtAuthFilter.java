// JwtAuthFilter
// Kollar om en förfrågan har en giltig JWT-token

package se.projektarbete.enterprise_projektarbete.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    // ----------------------------------------------------
    // Körs på varje request
    // Kollar om det finns en Bearer-token och om den är giltig
    // ----------------------------------------------------
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Ingen token → släpp igenom och fortsätt
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Ta ut själva token (hoppa över "Bearer ")
        String jwt = authHeader.substring(7);

        try {
            String username = jwtService.extractUsername(jwt);

            // Bara fortsätt om användarnamnet fanns och ingen redan är inloggad i contextet
            if (username != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                var userDetails = userDetailsService.loadUserByUsername(username);

                // Kolla att token är giltig
                if (jwtService.isTokenValid(jwt, userDetails)) {

                    var authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // Sätt användaren som inloggad i SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            // Släpp igenom requesten vidare i kedjan
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            // Om något går fel → 401 Unauthorized
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
