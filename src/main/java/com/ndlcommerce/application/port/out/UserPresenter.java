package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.user.UserResponseDTO;
import java.util.List;

public interface UserPresenter {
  UserResponseDTO prepareSuccessView(UserResponseDTO user);

  UserResponseDTO prepareFailView(String error);

  List<UserResponseDTO> prepareListSuccessView(List<UserResponseDTO> list);
}
