package com.winandronux.printmonitor.infrastructure.config;

import com.winandronux.printmonitor.domain.model.Role;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.UserEntity;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JpaUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin").isEmpty()) {
            UserEntity admin = UserEntity.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.SUPERUSER)
                .build();
            userRepository.save(admin);
            System.out.println("Default SuperUser created: admin / admin123");
        }
    }
}
