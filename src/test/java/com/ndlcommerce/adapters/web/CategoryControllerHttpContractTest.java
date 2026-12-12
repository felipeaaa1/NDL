package com.ndlcommerce.adapters.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ndlcommerce.adapters.in.web.CategoryController;
import com.ndlcommerce.adapters.in.web.presenter.CategoryResponseFormatter;
import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.service.CategoryRegisterInteractor;
import com.ndlcommerce.config.exception.GlobalExceptionHandler;
import com.ndlcommerce.domain.factory.implementation.CommonCategoryFactoryImp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class CategoryControllerHttpContractTest {

  private CategoryRegisterDsGateway gateway;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    gateway = mock(CategoryRegisterDsGateway.class);
    var interactor =
        new CategoryRegisterInteractor(
            gateway, new CategoryResponseFormatter(), new CommonCategoryFactoryImp());
    mockMvc =
        MockMvcBuilders.standaloneSetup(new CategoryController(interactor))
            .setControllerAdvice(
                new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes()))
            .build();
  }

  private CategoryGatewayResponseDTO category(UUID id, UUID parentId) {
    return new CategoryGatewayResponseDTO(
        id, "Electronics", parentId, LocalDateTime.parse("2026-08-12T10:00:00"));
  }

  @Test
  void givenValidBody_whenCreate_thenReturn200WithParentAndFormattedDate() throws Exception {
    UUID id = UUID.randomUUID();
    UUID parentId = UUID.randomUUID();
    when(gateway.existsById(parentId)).thenReturn(true);
    when(gateway.save(any())).thenReturn(category(id, parentId));

    mockMvc
        .perform(
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\",\"parentId\":\"" + parentId + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.name").value("Electronics"))
        .andExpect(jsonPath("$.parentId").value(parentId.toString()))
        .andExpect(jsonPath("$.createdAt").value("12/08/2026 10:00"));
    verify(gateway).save(new CategoryDbRequestDTO("Electronics", parentId));
  }

  @Test
  void givenShortName_whenCreate_thenReturnValidationError() throws Exception {
    mockMvc
        .perform(
            post("/category").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"A\"}"))
        .andExpect(status().isNotAcceptable())
        .andExpect(jsonPath("$.status").value(406))
        .andExpect(
            jsonPath("$.message")
                .value(
                    "Nome da categoria não é válido, deve ter no mínimo 3 e no máximo 50 caracteres"));
    verifyNoInteractions(gateway);
  }

  @Test
  void givenNameWith49Characters_whenCreate_thenAcceptIt() throws Exception {
    String name = "a".repeat(49);
    UUID id = UUID.randomUUID();
    when(gateway.save(any()))
        .thenReturn(
            new CategoryGatewayResponseDTO(id, name, null, LocalDateTime.of(2026, 8, 12, 10, 0)));

    mockMvc
        .perform(
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(name));
    verify(gateway).save(new CategoryDbRequestDTO(name, null));
  }

  @Test
  void givenNameWith50Characters_whenCreate_thenRejectItInDomain() throws Exception {
    mockMvc
        .perform(
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + "a".repeat(50) + "\"}"))
        .andExpect(status().isNotAcceptable())
        .andExpect(jsonPath("$.status").value(406));
    verifyNoInteractions(gateway);
  }

  @Test
  void givenDuplicateName_whenCreate_thenReturnConflict() throws Exception {
    when(gateway.existsByName("Electronics")).thenReturn(true);
    mockMvc
        .perform(
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").value("Categoria já cadastrada"));
    verify(gateway, never()).save(any());
  }

  @Test
  void givenMissingParent_whenCreate_thenReturnNotFound() throws Exception {
    UUID parentId = UUID.randomUUID();
    mockMvc
        .perform(
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\",\"parentId\":\"" + parentId + "\"}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Categoria pai não encontrada"));
    verify(gateway, never()).save(any());
  }

  @Test
  void givenFilter_whenSearch_thenForwardDefaultPageAndReturnFormattedContent() throws Exception {
    UUID id = UUID.randomUUID();
    UUID parentId = UUID.randomUUID();
    var page = new PaginatedResult<>(List.of(category(id, parentId)), 0, 10, 1, 1, true, true);
    when(gateway.list(new CategoryDbRequestDTO("Elect", parentId), 0, 10)).thenReturn(page);

    mockMvc
        .perform(
            post("/category/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Elect\",\"parentId\":\"" + parentId + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(id.toString()))
        .andExpect(jsonPath("$.content[0].parentId").value(parentId.toString()))
        .andExpect(jsonPath("$.content[0].createdAt").value("12/08/2026 10:00"))
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(10))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1));
    verify(gateway).list(new CategoryDbRequestDTO("Elect", parentId), 0, 10);
  }

  @Test
  void givenNoBody_whenSearch_thenUseEmptyFilterAndDefaults() throws Exception {
    when(gateway.list(new CategoryDbRequestDTO(null, null), 0, 10))
        .thenReturn(new PaginatedResult<>(List.of(), 0, 10, 0, 0, true, true));

    mockMvc
        .perform(post("/category/search"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty());
    verify(gateway).list(new CategoryDbRequestDTO(null, null), 0, 10);
  }

  @Test
  void givenExplicitPagination_whenSearch_thenForwardPageAndSize() throws Exception {
    when(gateway.list(new CategoryDbRequestDTO(null, null), 2, 5))
        .thenReturn(new PaginatedResult<>(List.of(), 2, 5, 12, 3, false, true));

    mockMvc
        .perform(post("/category/search").param("page", "2").param("size", "5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(2))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.totalElements").value(12))
        .andExpect(jsonPath("$.totalPages").value(3));
    verify(gateway).list(new CategoryDbRequestDTO(null, null), 2, 5);
  }

  @Test
  void givenExistingId_whenGet_thenReturnCategory() throws Exception {
    UUID id = UUID.randomUUID();
    UUID parentId = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(category(id, parentId)));
    mockMvc
        .perform(get("/category/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.parentId").value(parentId.toString()))
        .andExpect(jsonPath("$.createdAt").value("12/08/2026 10:00"));
  }

  @Test
  void givenMissingId_whenGet_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());
    mockMvc
        .perform(get("/category/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void givenMalformedId_whenGet_thenReturnBadRequest() throws Exception {
    mockMvc
        .perform(get("/category/not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
    verifyNoInteractions(gateway);
  }

  @Test
  void givenExistingId_whenUpdate_thenReturnCategory() throws Exception {
    UUID id = UUID.randomUUID();
    UUID parentId = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(category(id, null)));
    when(gateway.update(id, new CategoryDbRequestDTO("Electronics", parentId)))
        .thenReturn(category(id, parentId));
    mockMvc
        .perform(
            put("/category/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\",\"parentId\":\"" + parentId + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.parentId").value(parentId.toString()))
        .andExpect(jsonPath("$.createdAt").value("12/08/2026 10:00"));
    verify(gateway).update(id, new CategoryDbRequestDTO("Electronics", parentId));
  }

  @Test
  void givenMissingId_whenUpdate_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());
    mockMvc
        .perform(
            put("/category/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\"}"))
        .andExpect(status().isNotFound());
    verify(gateway, never()).update(any(), any());
  }

  @Test
  void givenExistingId_whenDelete_thenReturn200() throws Exception {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(category(id, null)));
    mockMvc.perform(delete("/category/" + id)).andExpect(status().isOk());
    verify(gateway).delete(id);
  }

  @Test
  void givenMissingId_whenDelete_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());
    mockMvc.perform(delete("/category/" + id)).andExpect(status().isNotFound());
    verify(gateway, never()).delete(any());
  }
}
