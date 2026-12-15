package com.titanforge.gym.config;

import com.titanforge.gym.model.User;
import com.titanforge.gym.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Optional local-only setup for a first staff account; never changes an existing account. */
@Component
@Profile("local & !prod")
public class LocalAdminBootstrap implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String username;
    private final String password;

    public LocalAdminBootstrap(UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              @Value("${app.bootstrap.enabled:false}") boolean enabled,
                              @Value("${app.bootstrap.username:}") String username,
                              @Value("${app.bootstrap.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        if (username.isBlank() || password.length() < 12) {
            throw new IllegalStateException("Local admin bootstrap requires a username and a password of at least 12 characters.");
        }
        if (userRepository.findByUsername(username).isPresent()) return;

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role("Admin")
                .build();
        userRepository.save(user);
    }
}
