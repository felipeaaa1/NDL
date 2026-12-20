package com.ndlcommerce;

import static org.assertj.core.api.Assertions.assertThat;

import com.ndlcommerce.adapters.in.web.exception.ProductExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = {NdlCommerceApplication.class, TestConfig.class})
@ActiveProfiles("test")
class NdlCommerceApplicationTests {

  @Autowired private ProductExceptionHandler productExceptionHandler;

  @Test
  void contextLoadsAndScansProductExceptionHandler() {
    assertThat(productExceptionHandler).isNotNull();
  }
}
