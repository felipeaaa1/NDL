package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.user.*;
import com.ndlcommerce.application.port.in.UserInputBoundary;
import com.ndlcommerce.application.port.out.EmailSender;
import com.ndlcommerce.application.port.out.EmailValidationDsGateway;
import com.ndlcommerce.application.port.out.UserPresenter;
import com.ndlcommerce.application.port.out.UserRegisterDsGateway;
import com.ndlcommerce.domain.factory.interfaces.UserFactory;
import com.ndlcommerce.domain.model.implementation.CommonUser;
import com.ndlcommerce.domain.model.interfaces.User;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserRegisterInteractor implements UserInputBoundary {

  final UserRegisterDsGateway userDsGateway;
  final UserPresenter userPresenter;
  final UserFactory userFactory;
  final EmailValidationDsGateway emailValidationDsGateway;
  final EmailSender emailSender;

  public UserRegisterInteractor(
      UserRegisterDsGateway userDsGateway,
      UserPresenter userPresenter,
      UserFactory userFactory,
      EmailValidationDsGateway emailValidationDsGateway,
      EmailSender emailSender) {
    this.userDsGateway = userDsGateway;
    this.userPresenter = userPresenter;
    this.userFactory = userFactory;
    this.emailValidationDsGateway = emailValidationDsGateway;
    this.emailSender = emailSender;
  }

  @Override
  public UserResponseDTO create(UserRequestDTO requestModel) {
    if (userDsGateway.existsByLogin(requestModel.getLogin())) {
      return userPresenter.prepareFailView("existsByName");
    }
    if (userDsGateway.existsByEmail(requestModel.getEmail())) {
      return userPresenter.prepareFailView("existsByEmail");
    }
    User user =
        userFactory.create(
            requestModel.getLogin(),
            requestModel.getEmail(),
            requestModel.getType(),
            requestModel.getPassword());
    if (!user.passwordIsValid()) {
      return userPresenter.prepareFailView("passwordIsValid");
    }
    if (!user.loginIsValid()) {
      return userPresenter.prepareFailView("nameIsValid");
    }
    UserDbRequestDTO userDsModel =
        new UserDbRequestDTO(user.getLogin(), user.getEmail(), user.getType(), user.getPassword());

    UserRecordDTO save = userDsGateway.save(userDsModel);

    UserResponseDTO accountResponseModel =
        new UserResponseDTO(
            save.id(),
            save.login(),
            save.email(),
            save.type().toString(),
            save.creationTime().toString());
    return userPresenter.prepareSuccessView(accountResponseModel);
  }

  @Override
  public List<UserResponseDTO> list(UserFilterDTO userFilterDTO, int page, int size) {

    UserDbRequestDTO userDbRequestDTO =
        new UserDbRequestDTO(
            userFilterDTO != null ? userFilterDTO.getLogin() : null,
            userFilterDTO != null ? userFilterDTO.getEmail() : null,
            userFilterDTO != null ? userFilterDTO.getType() : null);

    List<UserRecordDTO> list = userDsGateway.list(userDbRequestDTO);
    List<UserResponseDTO> responseList =
        list.stream()
            .map(
                user ->
                    new UserResponseDTO(
                        user.id(),
                        user.login(),
                        user.email(),
                        user.type().toString(),
                        user.creationTime().toString()))
            .toList();

    return userPresenter.prepareListSuccessView(responseList);
  }

  @Override
  public UserResponseDTO getById(UUID userId) {

    Optional<UserRecordDTO> opt = userDsGateway.findRecordById(userId);

    if (opt.isEmpty()) {
      return userPresenter.prepareFailView("NotFound");
    }
    UserRecordDTO user = opt.get();
    UserResponseDTO accountResponseModel =
        new UserResponseDTO(
            user.id(),
            user.login(),
            user.email(),
            user.type().toString(),
            user.creationTime().toString());
    return userPresenter.prepareSuccessView(accountResponseModel);
  }

  @Override
  public UserResponseDTO updateUser(UUID userId, UpdateUserDTO requestModel) {
    Optional<UserRecordDTO> opt = userDsGateway.findRecordById(userId);

    if (opt.isEmpty()) {
      return userPresenter.prepareFailView("NotFound");
    }

    if (requestModel.getLogin() != null
        && userDsGateway.existsByLoginAndNotId(requestModel.getLogin(), userId)) {
      return userPresenter.prepareFailView("existsByName");
    }
    if (requestModel.getEmail() != null
        && userDsGateway.existsByEmailAndNotId(requestModel.getEmail(), userId)) {
      return userPresenter.prepareFailView("existsByEmail");
    }

    UserRecordDTO userDB = opt.get();
    User user =
        new CommonUser(requestModel.getLogin(), requestModel.getEmail(), requestModel.getType());

    if (requestModel.getLogin() != null && !user.loginIsValid()) {
      return userPresenter.prepareFailView("nameIsValid");
    }

    UserDbRequestDTO userDsModel =
        new UserDbRequestDTO(user.getLogin(), user.getEmail(), user.getType());

    UserRecordDTO update = userDsGateway.update(userId, userDsModel);

    UserResponseDTO accountResponseModel =
        new UserResponseDTO(
            update.id(),
            update.login(),
            update.email(),
            update.type().toString(),
            update.creationTime().toString());

    return userPresenter.prepareSuccessView(accountResponseModel);
  }

  @Override
  public UserResponseDTO deleteUser(UUID uuid) {

    //    TODO: validar deletar user colocando acrtive como false;
    Optional<UserRecordDTO> opt = userDsGateway.findRecordById(uuid);

    if (opt.isEmpty()) {
      return userPresenter.prepareFailView("NotFound");
    }

    UserDbRequestDTO userDsModel =
        new UserDbRequestDTO(opt.get().login(), opt.get().email(), opt.get().type());
    userDsModel.setActive(false);
    UserRecordDTO update = userDsGateway.update(uuid, userDsModel);

    return userPresenter.prepareSuccessView(null);
  }

  @Override
  public UserResponseDTO sendValidationToken(UUID userId) throws IOException {
    Optional<UserRecordDTO> opt = userDsGateway.findRecordById(userId);
    if (opt.isEmpty()) {
      return userPresenter.prepareFailView("NotFound");
    }

    emailValidationDsGateway.markUsedPreviousTokens(opt.get().id());
    UUID validationToken = emailValidationDsGateway.createValidationToken(opt.get().id());

    emailSender.sendValidationEmail(opt.get().email(), "Validação de email", validationToken);

    return userPresenter.prepareSuccessView(null);
  }

  @Override
  public UserResponseDTO verifyEmail(UUID uuid) {

    Optional<EmailValidationRecordDTO> byId = emailValidationDsGateway.getById(uuid);

    if (byId.isEmpty()) {
      return userPresenter.prepareFailView("NotFound");
    }
    EmailValidationRecordDTO tokenRecord = byId.get();

    if (tokenRecord.expired() || tokenRecord.used()) {
      return userPresenter.prepareFailView("TokenNotValid");
    }

    Optional<UserRecordDTO> tokensUser = userDsGateway.findRecordById(tokenRecord.userId());
    if (tokensUser.isEmpty()) {
      return userPresenter.prepareFailView("UserRemoved");
    }

    userDsGateway.validateEmail(tokensUser.get().id());
    emailValidationDsGateway.markUsedToken(tokenRecord.id());

    return userPresenter.prepareSuccessView(null);
  }
}
