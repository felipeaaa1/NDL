package com.ndlcommerce.adapters.out.persistence.jpa.customer;

import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "customer", schema = "ecommerce")
public class CustomerJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @EqualsAndHashCode.Include
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private UserJpaEntity user;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(length = 50)
  private String contact;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(nullable = false)
  private boolean active = true;

  @Column(name = "created_by")
  private UUID createdBy;

  @CreationTimestamp
  @Column(name = "created_at", updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_by")
  private UUID updatedBy;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  public CustomerJpaEntity(
      UserJpaEntity user, String name, String contact, String address, UUID createdBy) {
    this.user = user;
    this.name = name;
    this.contact = contact;
    this.address = address;
    this.createdBy = createdBy;
  }

  public CustomerJpaEntity(UserJpaEntity user, String name, String contact, String address) {
    this.user = user;
    this.name = name;
    this.contact = contact;
    this.address = address;
  }
}
