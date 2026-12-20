package com.ndlcommerce.adapters.out.persistence.jpa.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaRepository;
import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import com.ndlcommerce.application.exception.BusinessException;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CustomerPersistenceAdapterTest {

  private final JpaCustomerRepository repository = mock(JpaCustomerRepository.class);
  private final UserJpaRepository userRepository = mock(UserJpaRepository.class);
  private final CurrentUserProvider currentUser = mock(CurrentUserProvider.class);
  private final CustomerPersistenceAdapter adapter =
      new CustomerPersistenceAdapter(repository, userRepository, currentUser);
  private final UUID currentUserId = UUID.randomUUID();
  private final LocalDateTime createdAt = LocalDateTime.of(2026, 8, 12, 10, 0);

  private UserJpaEntity user(UUID id, String login) {
    UserJpaEntity user = mock(UserJpaEntity.class);
    when(user.getId()).thenReturn(id);
    when(user.getLogin()).thenReturn(login);
    return user;
  }

  private CustomerJpaEntity entity(UserJpaEntity user) {
    CustomerJpaEntity entity = new CustomerJpaEntity(user, "John Doe", "1199999", "Street 1");
    entity.setId(UUID.randomUUID());
    entity.setCreatedAt(createdAt);
    return entity;
  }

  @Test
  void givenExistingUser_whenSave_thenPersistAuditAndMapToGatewayDto() {
    UUID userId = UUID.randomUUID();
    UserJpaEntity user = user(userId, "john");
    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(currentUser.getCurrentUserId()).thenReturn(currentUserId);
    when(repository.save(any(CustomerJpaEntity.class)))
        .thenAnswer(
            invocation -> {
              CustomerJpaEntity saved = invocation.getArgument(0);
              saved.setId(UUID.randomUUID());
              saved.setCreatedAt(createdAt);
              return saved;
            });

    CustomerGatewayResponseDTO result =
        adapter.save(new CustomerDbRequestDTO("John Doe", "1199999", "Street 1", true, userId));

    ArgumentCaptor<CustomerJpaEntity> captor = ArgumentCaptor.forClass(CustomerJpaEntity.class);
    verify(repository).save(captor.capture());
    assertThat(captor.getValue().getCreatedBy()).isEqualTo(currentUserId);
    assertThat(result.userId()).isEqualTo(userId);
    assertThat(result.userLogin()).isEqualTo("john");
    assertThat(result.name()).isEqualTo("John Doe");
    assertThat(result.createdAt()).isEqualTo(createdAt);
  }

  @Test
  void givenMissingUser_whenSave_thenFailWithoutPersisting() {
    UUID userId = UUID.randomUUID();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                adapter.save(
                    new CustomerDbRequestDTO("John Doe", "1199999", "Street 1", true, userId)))
        .isInstanceOf(BusinessException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void givenFilter_whenList_thenDelegateToCustomSearchAndMapResults() {
    UserJpaEntity user = user(UUID.randomUUID(), "john");
    when(repository.search("john", "John", null, true, 0, 10)).thenReturn(List.of(entity(user)));
    var filter = new CustomerDbRequestDTO("John", null, null, true, "john");

    List<CustomerGatewayResponseDTO> result = adapter.list(filter, 0, 10);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).userLogin()).isEqualTo("john");
  }

  @Test
  void givenUnknownId_whenFindById_thenReturnEmpty() {
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThat(adapter.findById(id)).isEmpty();
  }

  @Test
  void givenExistingCustomer_whenUpdate_thenKeepMissingFieldsAndAuditUpdater() {
    UserJpaEntity user = user(UUID.randomUUID(), "john");
    CustomerJpaEntity existing = entity(user);
    when(repository.findById(existing.getId())).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);
    when(currentUser.getCurrentUserId()).thenReturn(currentUserId);

    CustomerGatewayResponseDTO result =
        adapter.update(
            existing.getId(), new CustomerDbRequestDTO("New Name", null, null, true, (UUID) null));

    assertThat(existing.getName()).isEqualTo("New Name");
    assertThat(existing.getContact()).isEqualTo("1199999");
    assertThat(existing.getAddress()).isEqualTo("Street 1");
    assertThat(existing.getUpdatedBy()).isEqualTo(currentUserId);
    assertThat(result.name()).isEqualTo("New Name");
  }
}
