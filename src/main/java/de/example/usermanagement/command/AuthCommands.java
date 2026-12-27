package de.example.usermanagement.command;
import de.example.usermanagement.security.*;
import de.example.usermanagement.user.User;
import org.springframework.shell.core.command.annotation.*;
import org.springframework.stereotype.Component;
@Component
@CommandGroup(prefix="auth",name="Authentication")
public class AuthCommands {
  private final AuthService auth; private final SessionService session;
  public AuthCommands(AuthService auth,SessionService session){this.auth=auth;this.session=session;}
  @Command(name="login",description="Anmelden")
  public String login(@Option(longName="username",required=true) String username,
                      @Option(longName="password",required=true) String password){
    User user=auth.login(username,password); return "Angemeldet als "+user.getUsername()+" ["+user.getRole()+"].";
  }
  @Command(name="logout",description="Abmelden")
  public String logout(){session.logout();return "Abgemeldet.";}
  @Command(name="whoami",description="Aktuelle Sitzung anzeigen")
  public String whoami(){User u=session.requireUser();return u.getUsername()+" | "+u.getRole();}
}