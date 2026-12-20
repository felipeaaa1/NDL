package com.ndlcommerce.adapters.out.persistence.jpa.user;

import com.ndlcommerce.domain.UserType;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "password")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "app_user", schema = "ecommerce")
// TODO: adicionar created by e updated by com o user que esta criando/editando os usuários
public class UserJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(unique = true)
  private String login;

  private String password;

  @Column(name = "user_type")
  @Enumerated(EnumType.STRING)
  private UserType type;

  @Column(unique = true)
  private String email;

  @CreationTimestamp
  @Column(name = "created_at")
  private LocalDateTime creationTime;

  private UUID created_by;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updateTime;

  private UUID updated_by;

  @Column(nullable = false)
  private boolean enabled = true;

  @Column(name = "account_non_locked", nullable = false)
  private boolean accountNonLocked = false;

  @Column(name = "account_non_expired", nullable = false)
  private boolean accountNonExpired = true;

  @Column(name = "credentials_non_expired", nullable = false)
  private boolean credentialsNonExpired = true;

  @Column(name = "is_email_valid", nullable = false)
  private boolean isEmailValidated = false;

  public UserJpaEntity(
      String login, String email, UserType type, String password, UUID created_by) {
    this.login = login;
    this.email = email;
    this.type = type;
    this.password = password;
    this.created_by = created_by;
  }

  public UserJpaEntity(String login, String email, UserType type) {
    this.login = login;
    this.email = email;
    this.type = type;
  }

  public boolean isAccountNonExpired() {
    return this.accountNonExpired;
  }

  public boolean isAccountNonLocked() {
    return this.accountNonLocked;
  }

  public boolean isCredentialsNonExpired() {
    return this.credentialsNonExpired;
  }

  public boolean isEnabled() {
    return this.enabled && this.accountNonExpired && this.accountNonLocked;
  }
}
