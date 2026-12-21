import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// FIXED Configuration 1: Least Privilege & Proper Rule Order
@Configuration
public class SecurityConfigFixed {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // FIX 1: Put specific rules BEFORE broader rules.
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")
                // FIX 2: Deny unauthenticated access to everything else by default.
                .anyRequest().authenticated()
            )
            // FIX 3: Enable authentication so users can actually log in.
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
