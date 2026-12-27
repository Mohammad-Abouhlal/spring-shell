package de.example.usermanagement.security;

import de.example.usermanagement.user.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapServiceTest {

    @Test
    void createsFirstAdminWithEncodedPassword() {
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(users.countByRoleAndEnabledTrue(Role.ADMIN)).thenReturn(0L);
        when(users.existsByUsernameIgnoreCase("root")).thenReturn(false);
        when(users.existsByEmailIgnoreCase("root@example.org")).thenReturn(false);
        when(encoder.encode("a-very-long-password")).thenReturn("bcrypt-hash");
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = new AdminBootstrapService(users, encoder)
                .initializeFirstAdmin("root", "root@example.org", "a-very-long-password");

        assertThat(result.getRole()).isEqualTo(Role.ADMIN);
        assertThat(result.getPasswordHash()).isEqualTo("bcrypt-hash");
    }

    @Test
    void refusesBootstrapWhenAdminAlreadyExists() {
        UserRepository users = mock(UserRepository.class);
        when(users.countByRoleAndEnabledTrue(Role.ADMIN)).thenReturn(1L);

        AdminBootstrapService service = new AdminBootstrapService(users, mock(PasswordEncoder.class));

        assertThatThrownBy(() -> service.initializeFirstAdmin("root", "root@example.org",
                "a-very-long-password")).isInstanceOf(IllegalStateException.class);
        verify(users, never()).save(any());
    }
}