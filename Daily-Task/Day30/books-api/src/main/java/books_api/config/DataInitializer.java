package books_api.config;

import books_api.entity.Role;
import books_api.entity.User;
import books_api.repository.RoleRepository;
import books_api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role("USER")));
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ADMIN")));

        if (!userRepository.existsByUsername("user")) {
            User regularUser = new User("user", passwordEncoder.encode("user123"));
            regularUser.addRole(userRole);
            userRepository.save(regularUser);
        }

        if (!userRepository.existsByUsername("admin")) {
            User adminUser = new User("admin", passwordEncoder.encode("admin123"));
            adminUser.addRole(adminRole);
            userRepository.save(adminUser);
        }
    }
}
