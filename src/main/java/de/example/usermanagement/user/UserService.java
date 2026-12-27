package de.example.usermanagement.user;
import de.example.usermanagement.security.SessionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional
public class UserService {
  private final UserRepository repo; private final PasswordEncoder encoder; private final SessionService session;
  public UserService(UserRepository repo,PasswordEncoder encoder,SessionService session){
    this.repo=repo;this.encoder=encoder;this.session=session;
  }
  public User create(String username,String email,String password,Role role,String first,String last,String address,String phone){
    require(Role.ADMIN);
    String u=username.trim(), e=email.trim().toLowerCase(Locale.ROOT);
    if(repo.existsByUsernameIgnoreCase(u)) throw new IllegalArgumentException("Username bereits vergeben.");
    if(repo.existsByEmailIgnoreCase(e)) throw new IllegalArgumentException("E-Mail bereits vergeben.");
    validatePassword(password);
    User user=new User(u,e,encoder.encode(password),role);
    user.updateProfile(e,first,last,address,phone);
    return repo.save(user);
  }
  @Transactional(readOnly=true) public List<User> findAll(){require(Role.ADMIN,Role.MANAGER);return repo.findAll();}
  @Transactional(readOnly=true) public User findById(long id){
    User current=session.requireUser();
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(!current.getId().equals(target.getId())) require(Role.ADMIN,Role.MANAGER);
    return target;
  }
  @Transactional(readOnly=true) public List<User> search(String term){
    require(Role.ADMIN,Role.MANAGER); String q=term.trim();
    return repo.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(q,q);
  }
  public User update(long id,String email,String first,String last,String address,String phone){
    User current=session.requireUser();
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(!current.getId().equals(target.getId())) require(Role.ADMIN,Role.MANAGER);
    String e=email.trim().toLowerCase(Locale.ROOT);
    repo.findByEmailIgnoreCase(e).filter(other->!other.getId().equals(id))
      .ifPresent(other->{throw new IllegalArgumentException("E-Mail bereits vergeben.");});
    target.updateProfile(e,first,last,address,phone); return target;
  }
  public void delete(long id){
    require(Role.ADMIN);
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(target.getRole()==Role.ADMIN && target.isEnabled() && repo.countByRoleAndEnabledTrue(Role.ADMIN)<=1)
      throw new IllegalStateException("Letzter aktiver ADMIN darf nicht gelöscht werden.");
    repo.delete(target);
  }
  public User changeRole(long id,Role role){
    require(Role.ADMIN);
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(target.getRole()==Role.ADMIN && role!=Role.ADMIN && target.isEnabled() && repo.countByRoleAndEnabledTrue(Role.ADMIN)<=1)
      throw new IllegalStateException("Letzter aktiver ADMIN darf nicht herabgestuft werden.");
    target.changeRole(role); return target;
  }
  public User changePassword(long id,String password){
    User current=session.requireUser();
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(!current.getId().equals(target.getId())) require(Role.ADMIN);
    validatePassword(password); target.changePassword(encoder.encode(password)); return target;
  }
  public User setEnabled(long id,boolean enabled){
    require(Role.ADMIN);
    User target=repo.findById(id).orElseThrow(()->new IllegalArgumentException("User nicht gefunden: "+id));
    if(!enabled && target.getRole()==Role.ADMIN && target.isEnabled() && repo.countByRoleAndEnabledTrue(Role.ADMIN)<=1)
      throw new IllegalStateException("Letzter aktiver ADMIN darf nicht deaktiviert werden.");
    target.setEnabled(enabled); return target;
  }
  private void require(Role... roles){
    Role actual=session.requireUser().getRole();
    if(Arrays.stream(roles).noneMatch(r->r==actual)) throw new SecurityException("Keine Berechtigung.");
  }
  private void validatePassword(String password){
    if(password==null || password.length()<4) throw new IllegalArgumentException("Passwort muss mindestens 12 Zeichen lang sein.");
  }
}