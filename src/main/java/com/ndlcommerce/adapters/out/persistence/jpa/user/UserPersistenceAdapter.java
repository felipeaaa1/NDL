package com.ndlcommerce.adapters.out.persistence.jpa.user;

import com.ndlcommerce.application.dto.user.AuthenticatedUserDTO;
import com.ndlcommerce.application.dto.user.UserDbRequestDTO;
import com.ndlcommerce.application.dto.user.UserGatewayResponseDTO;
import com.ndlcommerce.application.dto.user.UserRecordDTO;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.application.port.out.UserCredentialsGateway;
import com.ndlcommerce.application.port.out.UserRegisterDsGateway;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceAdapter implements UserRegisterDsGateway, UserCredentialsGateway {

  private final UserJpaRepository repository;
  private final PasswordEncoder encoder;
  private final CurrentUserProvider currentUserProvider;

  public UserPersistenceAdapter(
      UserJpaRepository repository,
      PasswordEncoder encoder,
      CurrentUserProvider currentUserProvider) {
    this.repository = repository;
    this.encoder = encoder;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean existsByLogin(String login) {
    return repository.existsByLogin(login);
  }

  @Override
  public boolean existsByEmail(String email) {
    return repository.existsByEmail(email);
  }

  @Override
  public boolean existsByLoginAndNotId(String login, UUID id) {
    return repository.existsByLoginAndIdNot(login, id);
  }

  @Override
  public UserRecordDTO save(UserDbRequestDTO user) {

    UUID loggedUserId = currentUserProvider.getCurrentUserId();
    UserJpaEntity entity =
        new UserJpaEntity(
            user.getLogin(),
            user.getEmail(),
            user.getType(),
            encoder.encode(user.getPassword()),
            loggedUserId);
    return toRecord(repository.save(entity));
  }

  @Override
  public List<UserRecordDTO> list(UserDbRequestDTO requestDTO) {
    UserJpaEntity probe =
        new UserJpaEntity(requestDTO.getLogin(), requestDTO.getEmail(), requestDTO.getType());

    ExampleMatcher matcher =
        ExampleMatcher.matching()
            .withIgnoreCase()
            .withIgnoreNullValues()
            .withIgnorePaths(
                "id",
                "password",
                "creationTime",
                "updateTime",
                "enabled",
                "accountNonLocked",
                "accountNonExpired",
                "credentialsNonExpired",
                "isEmailValidated")
            .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

    Example<UserJpaEntity> example = Example.of(probe, matcher);

    return repository.findAll(example).stream().map(UserPersistenceAdapter::toRecord).toList();
  }

  @Override
  public Optional<UserGatewayResponseDTO> getById(UUID userId) {
    return repository.findById(userId).map(UserPersistenceAdapter::mapperToUserGatewayResponseDTO);
  }

  @Override
  public Optional<UserRecordDTO> findRecordById(UUID userId) {
    return repository.findById(userId).map(UserPersistenceAdapter::toRecord);
  }

  @Override
  public UserRecordDTO update(UUID uuid, UserDbRequestDTO userDsModel) {
    Optional<UserJpaEntity> byId = repository.findById(uuid);

    if (byId.isEmpty()) {
      return null;
    }
    UserJpaEntity user = byId.get();
    user.setLogin(userDsModel.getLogin() == null ? user.getLogin() : userDsModel.getLogin());
    user.setType(
        userDsModel.getType() == null || userDsModel.getType().toString().isEmpty()
            ? user.getType()
            : userDsModel.getType());
    user.setEmail(userDsModel.getEmail() == null ? user.getEmail() : userDsModel.getEmail());
    user.setUpdated_by(currentUserProvider.getCurrentUserId());
    return toRecord(repository.save(user));
  }

  @Override
  public boolean existsByEmailAndNotId(String email, UUID userId) {
    return repository.existsByEmailAndIdNot(email, userId);
  }

  @Override
  public void validateEmail(UUID uuid) {
    Optional<UserJpaEntity> byId = repository.findById(uuid);

    if (byId.isEmpty()) {
      return;
    }

    UserJpaEntity user = byId.get();
    user.setEmailValidated(true);
    repository.save(user);
  }

  @Override
  public Optional<AuthenticatedUserDTO> findActiveByLogin(String login) {
    return Optional.ofNullable(repository.findByLoginAndEnabledIsTrue(login))
        .map(
            user ->
                new AuthenticatedUserDTO(
                    user.getId(),
                    user.getLogin(),
                    user.getPassword(),
                    user.getType(),
                    user.isEnabled(),
                    user.isAccountNonLocked(),
                    user.isAccountNonExpired(),
                    user.isCredentialsNonExpired(),
                    user.isEmailValidated()));
  }

  private static UserRecordDTO toRecord(UserJpaEntity user) {
    return new UserRecordDTO(
        user.getId(), user.getLogin(), user.getEmail(), user.getType(), user.getCreationTime());
  }

  private static UserGatewayResponseDTO mapperToUserGatewayResponseDTO(
      UserJpaEntity userDataMapper) {
    return new UserGatewayResponseDTO(
        userDataMapper.getId(),
        userDataMapper.getLogin(),
        userDataMapper.getType(),
        userDataMapper.getEmail(),
        userDataMapper.isEnabled());
  }
}
