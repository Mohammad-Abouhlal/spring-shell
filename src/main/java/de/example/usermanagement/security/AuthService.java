package de.example.usermanagement.security;
import de.example.usermanagement.user.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class AuthService {
  private final UserRepository users; private final PasswordEncoder encoder; private final SessionService session;
  public AuthService(UserRepository users,PasswordEncoder encoder,SessionService session){
    this.users=users;this.encoder=encoder;this.session=session;
  }
  public User login(String username,String password){
    User user=users.findByUsernameIgnoreCase(username.trim())
      .orElseThrow(()->new SecurityException("Ungültige Zugangsdaten."));
    if(!user.isEnabled() || !encoder.matches(password,user.getPasswordHash()))
      throw new SecurityException("Ungültige Zugangsdaten oder Benutzer deaktiviert.");
    session.login(user); return user;
  }
}