package de.example.usermanagement.security;

import de.example.usermanagement.user.Role;
import de.example.usermanagement.user.User;
import de.example.usermanagement.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminBootstrapService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User initializeFirstAdmin(String username, String email, String rawPassword) {
        if (users.countByRoleAndEnabledTrue(Role.ADMIN) > 0) {
            throw new IllegalStateException("Ein aktiver ADMIN existiert bereits. Bootstrap ist gesperrt.");
        }
        if (rawPassword == null || rawPassword.length() < 12) {
            throw new IllegalArgumentException("Passwort muss mindestens 12 Zeichen lang sein.");
        }
        if (users.existsByUsernameIgnoreCase(username.trim())) {
            throw new IllegalArgumentException("Username ist bereits vergeben.");
        }
        if (users.existsByEmailIgnoreCase(email.trim())) {
            throw new IllegalArgumentException("E-Mail ist bereits vergeben.");
        }

        User admin = new User(username.trim(), email.trim().toLowerCase(),
                passwordEncoder.encode(rawPassword), Role.ADMIN);
        return users.save(admin);
    }
}