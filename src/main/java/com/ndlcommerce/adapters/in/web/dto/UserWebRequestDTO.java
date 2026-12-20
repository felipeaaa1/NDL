package com.ndlcommerce.adapters.in.web.dto;

import com.ndlcommerce.domain.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "Usuário")
public record UserWebRequestDTO(
    @Schema(example = "common user") @NotBlank @Size(min = 4, max = 50) String login,
    @Schema(example = "Password")
        @NotBlank
        @Size(
            min = 5,
            message =
                "Senha inválida, senha deve ter no mínimo 5 caracteres, uma letra maiúscula e uma minuscula")
        String password,
    @Schema(example = "teste@teste.com") @NotBlank @Email(message = "E-mail inválido") String email,
    @NotNull UserType type) {}
