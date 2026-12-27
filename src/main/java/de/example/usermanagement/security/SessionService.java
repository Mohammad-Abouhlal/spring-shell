package de.example.usermanagement.security;
import de.example.usermanagement.user.User;
import org.springframework.stereotype.Service;
import java.util.Optional;
@Service
public class SessionService {
  private User currentUser;
  public void login(User user){currentUser=user;}
  public void logout(){currentUser=null;}
  public Optional<User> currentUser(){return Optional.ofNullable(currentUser);}
  public boolean isAuthenticated(){return currentUser!=null;}
  public User requireUser(){
    return currentUser().orElseThrow(()->new IllegalStateException("Bitte zuerst mit 'auth login' anmelden."));
  }
}