package de.example.usermanagement.user;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<User,Long> {
  Optional<User> findByUsernameIgnoreCase(String username);
  Optional<User> findByEmailIgnoreCase(String email);
  boolean existsByUsernameIgnoreCase(String username);
  boolean existsByEmailIgnoreCase(String email);
  List<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(String username,String email);
  long countByRoleAndEnabledTrue(Role role);
}