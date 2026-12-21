import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// FLAWED Configuration 1: Open Access & Wrong Rule Order
@Configuration
public class SecurityConfigFlawed {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // FLAW 1: Broad rule placed BEFORE the specific admin rule.
                // Spring Security checks rules top-to-bottom, so /api/admin/** matches here first!
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // FLAW 2: Leaves every other endpoint completely public by default.
                .anyRequest().permitAll()
            );
        // FLAW 3: No authentication method (httpBasic / formLogin) configured.

        return http.build();
    }
}
