package de.example.usermanagement.security;
import de.example.usermanagement.user.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class SessionServiceTest {
  @Test void loginStoresUserAndLogoutClearsSession(){
    SessionService session=new SessionService();
    User user=new User("alice","alice@example.org","hash",Role.USER);
    session.login(user);
    assertThat(session.requireUser()).isSameAs(user);
    session.logout();
    assertThat(session.isAuthenticated()).isFalse();
    assertThatThrownBy(session::requireUser).isInstanceOf(IllegalStateException.class);
  }
}