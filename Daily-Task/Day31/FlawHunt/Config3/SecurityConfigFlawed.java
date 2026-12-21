import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

// FLAWED Configuration 3: Missing @EnableMethodSecurity, Double ROLE_ Prefix & Unprotected Writes
@Configuration
@EnableWebSecurity
// FLAW 1: Missing @EnableMethodSecurity, so @PreAuthorize annotations are silently ignored!
public class SecurityConfigFlawed {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // FLAW 2: Passing "ROLE_ADMIN" to hasRole() adds another "ROLE_" prefix
                // and checks for "ROLE_ROLE_ADMIN" (throws error or denies valid ADMINs).
                .requestMatchers("/api/admin/**").hasRole("ROLE_ADMIN")
                // FLAW 3: Allows anyone to create or delete books without authentication.
                .requestMatchers(HttpMethod.POST, "/api/books/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/books/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
