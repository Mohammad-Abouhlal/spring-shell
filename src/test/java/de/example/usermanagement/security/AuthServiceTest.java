package de.example.usermanagement.security;
import de.example.usermanagement.user.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuthServiceTest {
  @Test void validCredentialsCreateSession(){
    UserRepository repo=mock(UserRepository.class); PasswordEncoder encoder=mock(PasswordEncoder.class);
    SessionService session=new SessionService();
    User user=new User("alice","alice@example.org","hash",Role.USER);
    when(repo.findByUsernameIgnoreCase("alice")).thenReturn(Optional.of(user));
    when(encoder.matches("correct-password","hash")).thenReturn(true);
    AuthService service=new AuthService(repo,encoder,session);
    assertThat(service.login("alice","correct-password")).isSameAs(user);
    assertThat(session.isAuthenticated()).isTrue();
  }
  @Test void invalidCredentialsAreRejected(){
    UserRepository repo=mock(UserRepository.class); PasswordEncoder encoder=mock(PasswordEncoder.class);
    when(repo.findByUsernameIgnoreCase("nobody")).thenReturn(Optional.empty());
    AuthService service=new AuthService(repo,encoder,new SessionService());
    assertThatThrownBy(()->service.login("nobody","secret")).isInstanceOf(SecurityException.class);
  }
}