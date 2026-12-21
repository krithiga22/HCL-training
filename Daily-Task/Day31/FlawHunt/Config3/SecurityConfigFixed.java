import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

// FIXED Configuration 3: Method Security Enabled, Correct Role Name & Protected Writes
@Configuration
@EnableWebSecurity
// FIX 1: Enable method-level security so @PreAuthorize rules actually run.
@EnableMethodSecurity
public class SecurityConfigFixed {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // FIX 2: Pass "ADMIN" (without "ROLE_") to hasRole().
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // FIX 3: Restrict write operations (POST / DELETE) to ADMIN only.
                .requestMatchers(HttpMethod.GET, "/api/books/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/books/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/books/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
