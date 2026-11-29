package com.example.fake_coupang.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class TestUserInitializer {

    @Bean
    public ApplicationRunner initializeTestUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${app.test-user.password:}") String password
    ) {
        return args -> {

            if (password.isBlank()) {
                return;
            }

            String email = "test@example.com";

            var existingUser =
                    userRepository.findByEmailIgnoreCase(email);

            if (existingUser.isEmpty()) {

                User user = User.create(
                        email,
                        passwordEncoder.encode(password),
                        "테스터"
                );

                userRepository.save(user);

            } else {

                // 기존 평문 테스트 계정만 BCrypt로 변경
                jdbcTemplate.update("""
                        UPDATE users
                        SET password = ?
                        WHERE id = ?
                          AND password = '{noop}password123'
                        """,
                        passwordEncoder.encode(password),
                        existingUser.get().getId()
                );
            }
        };
    }
}