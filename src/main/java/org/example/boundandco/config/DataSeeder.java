package org.example.boundandco.config;

import org.example.boundandco.model.Role;
import org.example.boundandco.model.User;
import org.example.boundandco.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!userRepository.existsByEmail("admin@boundandco.com")) {
                User admin = new User();
                admin.setFullName("Bound Admin");
                admin.setEmail("admin@boundandco.com");
                admin.setPassword(passwordEncoder.encode("admin1234"));
                admin.setRole(Role.ROLE_ADMIN);
                userRepository.save(admin);
            }
        };
    }
}
