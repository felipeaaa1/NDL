package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.user.UserDbRequestDTO;
import com.ndlcommerce.application.dto.user.UserRecordDTO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRegisterDsGateway extends UserLookupPort {
  boolean existsByLogin(String login);

  boolean existsByEmail(String email);

  boolean existsByLoginAndNotId(String login, UUID id);

  UserRecordDTO save(UserDbRequestDTO requestDTO);

  List<UserRecordDTO> list(UserDbRequestDTO requestDTO);

  Optional<UserRecordDTO> findRecordById(UUID userId);

  UserRecordDTO update(UUID uuid, UserDbRequestDTO userDsModel);

  boolean existsByEmailAndNotId(String email, UUID userId);

  void validateEmail(UUID uuid);
}
