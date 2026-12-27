package de.example.usermanagement.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(nullable=false, unique=true, length=50)
  private String username;
  @Column(nullable=false, unique=true, length=254)
  private String email;
  @Column(name="password_hash", nullable=false, length=100)
  private String passwordHash;
  @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
  private Role role;
  @Column(name="first_name", length=80) private String firstName;
  @Column(name="last_name", length=80) private String lastName;
  @Column(length=255) private String address;
  @Column(name="phone_number", length=30) private String phoneNumber;
  @Column(nullable=false) private boolean enabled=true;
  @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
  @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;

  protected User() {}
  public User(String username, String email, String passwordHash, Role role) {
    this.username=username; this.email=email; this.passwordHash=passwordHash; this.role=role;
  }
  @PrePersist void created() {
    var now=LocalDateTime.now(); createdAt=now; updatedAt=now;
  }
  @PreUpdate void updated() { updatedAt=LocalDateTime.now(); }
  public void updateProfile(String email, String firstName, String lastName, String address, String phoneNumber) {
    this.email=email; this.firstName=firstName; this.lastName=lastName;
    this.address=address; this.phoneNumber=phoneNumber;
  }
  public void changeRole(Role role) { this.role=role; }
  public void changePassword(String hash) { this.passwordHash=hash; }
  public void setEnabled(boolean enabled) { this.enabled=enabled; }
  public Long getId(){return id;} public String getUsername(){return username;}
  public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
  public Role getRole(){return role;} public String getFirstName(){return firstName;}
  public String getLastName(){return lastName;} public String getAddress(){return address;}
  public String getPhoneNumber(){return phoneNumber;} public boolean isEnabled(){return enabled;}
  public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}