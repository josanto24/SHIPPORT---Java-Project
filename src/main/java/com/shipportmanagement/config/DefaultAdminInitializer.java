package com.shipportmanagement.config;

import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.repository.UserRepository;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;

/**
 * Creates the initial administrator only when no administrator account exists,
 * then upgrades legacy plaintext passwords without changing their values.
 */
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BcryptSha256PasswordEncoder passwordEncoder;
    private final String initialAdminPassword;

    public DefaultAdminInitializer(UserRepository userRepository, BcryptSha256PasswordEncoder passwordEncoder,
                                   @Value("${shipport.admin.initial-password:admin123}") String initialAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAdminPassword = initialAdminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
            User admin = new User("Administrator", "admin", passwordEncoder.encode(initialAdminPassword), UserRole.ADMIN);
            userRepository.save(admin);
        }

        userRepository.findAll().stream()
                .filter(user -> !passwordEncoder.isEncoded(user.getPassword()))
                .forEach(user -> user.setPassword(passwordEncoder.encode(user.getPassword())));
        userRepository.flush();
    }
}
