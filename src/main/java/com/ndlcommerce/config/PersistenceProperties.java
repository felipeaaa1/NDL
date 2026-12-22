package com.ndlcommerce.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties("app.persistence")
@Validated
public record PersistenceProperties(@NotNull @DefaultValue("jpa") Provider provider) {

  public enum Provider {
    JPA,
    MONGO
  }
}
