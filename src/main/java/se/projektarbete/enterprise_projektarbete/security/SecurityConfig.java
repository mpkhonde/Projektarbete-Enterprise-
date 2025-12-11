// ===============================
// SecurityConfig
// Sköter säkerhet, inloggning, roller och lösenord
// ===============================

package se.projektarbete.enterprise_projektarbete.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    // Hämtar användare från databasen
    private final CustomUserDetailsService userDetailsService;

    // Filter som läser och kollar JWT-token
    private final JwtAuthFilter jwtAuthFilter;

    // ===============================
    // Huvudinställningar för säkerhet
    // ===============================
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Vi använder JWT → ingen session och ingen CSRF
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // ================== RÄTTIGHETER ==================
                .authorizeHttpRequests(auth -> auth

                        // Sidor och filer som alla får se
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/admin.html",
                                "/user.html",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // Auth-API: öppet för registrering, inloggning och verifiering
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/verify"
                        ).permitAll()

                        // ADMIN-API: bara admin får använda dessa
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // API som kräver att man är inloggad
                        .requestMatchers("/api/user/**").authenticated()
                        .requestMatchers("/api/todos/**").authenticated()

                        // Allt annat: tillåts just nu
                        // (kan ändras till denyAll om man vill låsa ner mer)
                        .anyRequest().permitAll()
                )

                // ================== HEADERS & SKYDD ==================
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives(
                                        "default-src 'self'; " +
                                                "script-src 'self' 'unsafe-inline'; " +
                                                "style-src 'self' 'unsafe-inline'; " +
                                                "img-src 'self' data:; " +
                                                "object-src 'none'; " +
                                                "base-uri 'self'; " +
                                                "frame-ancestors 'self'; " +
                                                "form-action 'self';"
                                )
                        )
                        // Tillåter t.ex. H2-console i samma origin
                        .frameOptions(frame -> frame.sameOrigin())
                )

                // ================== FILTER & INLOGGNING ==================
                // Säger åt Spring vilken authenticationProvider vi använder
                .authenticationProvider(authenticationProvider())
                // Lägger in vårt JWT-filter före det vanliga inloggningsfiltret
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ===============================
    // Koppling mellan vår userDetailsService och lösenord
    // ===============================
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        // Här säger vi hur användare ska hämtas
        provider.setUserDetailsService(userDetailsService);
        // Här säger vi hur lösenord ska kontrolleras (BCrypt)
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ===============================
    // Lösenordskodare (hashar lösenord)
    // ===============================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ===============================
    // AuthenticationManager som används vid inloggning
    // ===============================
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
