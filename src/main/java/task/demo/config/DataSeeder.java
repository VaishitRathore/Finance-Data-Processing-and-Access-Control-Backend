package task.demo.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import task.demo.entity.Role;
import task.demo.entity.User;
import task.demo.repository.UserRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.full-name}")
    private String adminName;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedUserIfMissing(adminEmail, adminName, adminPassword, Role.ADMIN);
        
        // Seed analyst and viewer for testing/demonstration without needing registration APIs yet
        seedUserIfMissing("analyst@financedashboard.com", "Data Analyst", "Analyst@123", Role.ANALYST);
        seedUserIfMissing("viewer@financedashboard.com", "General Viewer", "Viewer@123", Role.VIEWER);
        
        log.info("Database seeding verification completed.");
    }

    private void seedUserIfMissing(String email, String name, String rawPassword, Role role) {
        if (!userRepository.existsByEmail(email)) {
            User user = User.builder()
                    .email(email)
                    .name(name)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .active(true)
                    .build();
            userRepository.save(user);
            log.info("Seeded user [{}] with role [{}]", email, role);
        }
    }
}
