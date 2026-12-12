package com.ndlcommerce.adapters.in.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CustomerWebRequestDTO(
    @NotNull UUID userID,
    @Size(
            min = 4,
            max = 50,
            message = "Nome do Cliente não é válido. Nome deve ter entre 4 e 50 caracteres.")
        @NotNull(message = "Nome do Cliente não é válido. Nome deve ter entre 4 e 50 caracteres.")
        String name,
    @NotNull(message = "tamanho deve ser entre 4 e 50") String contact,
    @NotNull String address) {}
