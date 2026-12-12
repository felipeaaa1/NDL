package com.ndlcommerce.adapters.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.CategoryController;
import com.ndlcommerce.adapters.persistence.user.JpaUserRepository;
import com.ndlcommerce.application.port.in.CategoryInputBoundary;
import com.ndlcommerce.config.SecurityConfiguration;
import com.ndlcommerce.config.TokenService;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(CategoryController.class)
@Import(SecurityConfiguration.class)
class CategoryControllerSecurityTest {

  @Autowired private MockMvc mockMvc;
  @MockBean private CategoryInputBoundary categoryInputBoundary;
  @MockBean private TokenService tokenService;
  @MockBean private JpaUserRepository userRepository;

  static Stream<Arguments> writeRequests() {
    String id = UUID.randomUUID().toString();
    return Stream.of(
        Arguments.of(
            "create",
            post("/category")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\"}")),
        Arguments.of(
            "updateCategory",
            put("/category/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Electronics\"}")),
        Arguments.of("deleteCategory", delete("/category/" + id)));
  }

  static Stream<Arguments> readRequests() {
    return Stream.of(
        Arguments.of("getById", get("/category/" + UUID.randomUUID())),
        Arguments.of("list", post("/category/search")));
  }

  @ParameterizedTest
  @MethodSource("writeRequests")
  void givenAnonymousUser_whenWrite_thenDeny(String method, MockHttpServletRequestBuilder request)
      throws Exception {
    mockMvc.perform(request).andExpect(status().isForbidden());
    verifyNoInteractions(categoryInputBoundary);
  }

  @ParameterizedTest
  @MethodSource("writeRequests")
  void givenNonAdmin_whenWrite_thenDeny(String method, MockHttpServletRequestBuilder request)
      throws Exception {
    mockMvc.perform(request.with(user("customer").roles("USER"))).andExpect(status().isForbidden());
    verifyNoInteractions(categoryInputBoundary);
  }

  @ParameterizedTest
  @MethodSource("writeRequests")
  void givenAdmin_whenWrite_thenAllow(String method, MockHttpServletRequestBuilder request)
      throws Exception {
    mockMvc.perform(request.with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    assertThat(mockingDetails(categoryInputBoundary).getInvocations())
        .extracting(invocation -> invocation.getMethod().getName())
        .containsExactly(method);
  }

  @ParameterizedTest
  @MethodSource("readRequests")
  void givenAnonymousUser_whenRead_thenDeny(String method, MockHttpServletRequestBuilder request)
      throws Exception {
    mockMvc.perform(request).andExpect(status().isForbidden());
    verifyNoInteractions(categoryInputBoundary);
  }

  @ParameterizedTest
  @MethodSource("readRequests")
  void givenAuthenticatedUser_whenRead_thenAllow(
      String method, MockHttpServletRequestBuilder request) throws Exception {
    mockMvc.perform(request.with(user("customer").roles("USER"))).andExpect(status().isOk());
    assertThat(mockingDetails(categoryInputBoundary).getInvocations())
        .extracting(invocation -> invocation.getMethod().getName())
        .containsExactly(method);
  }
}
