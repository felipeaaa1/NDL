package com.ndlcommerce.useCase.interfaces.user;

import com.ndlcommerce.adapters.persistence.user.UserDataMapper;
import com.ndlcommerce.application.port.out.UserLookupPort;
import com.ndlcommerce.useCase.request.user.UserDbRequestDTO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRegisterDsGateway extends UserLookupPort {
  boolean existsByLogin(String login);

  boolean existsByEmail(String email);

  boolean existsByLoginAndNotId(String login, UUID id);

  UserDataMapper save(UserDbRequestDTO requestDTO);

  List<UserDataMapper> list(UserDbRequestDTO requestDTO);

  /** Transitional: UserRegisterInteractor still needs the entity; remove when it migrates. */
  Optional<UserDataMapper> findDataMapperById(UUID userId);

  UserDataMapper update(UUID uuid, UserDbRequestDTO userDsModel);

  boolean existsByEmailAndNotId(String email, UUID userId);

  void delete(UserDataMapper userDataMapper);

  void validateEmail(UUID uuid);
}
