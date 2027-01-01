package com.ndlcommerce.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ndlcommerce.config.PersistenceProperties.Provider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class PersistencePropertiesTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner().withUserConfiguration(PersistenceConfiguration.class);

  @Test
  void shouldDefaultToJpaWhenPropertyIsAbsent() {
    runner.run(
        context ->
            assertThat(context.getBean(PersistenceProperties.class).provider())
                .isEqualTo(Provider.JPA));
  }

  @Test
  void shouldBindJPAInLowerCase() {
    runner
        .withPropertyValues("app.persistence.provider=jpa")
        .run(
            context ->
                assertThat(context.getBean(PersistenceProperties.class).provider())
                    .isEqualTo(Provider.JPA));
  }

  @Test
  void shouldBindJPAInUpperCase() {
    runner
        .withPropertyValues("app.persistence.provider=JPA")
        .run(
            context ->
                assertThat(context.getBean(PersistenceProperties.class).provider())
                    .isEqualTo(Provider.JPA));
  }

  @Test
  void shouldBindMongoInLowerCase() {
    runner
        .withPropertyValues("app.persistence.provider=mongo")
        .run(
            context ->
                assertThat(context.getBean(PersistenceProperties.class).provider())
                    .isEqualTo(Provider.MONGO));
  }

  @Test
  void shouldBindMongoInUpperCase() {
    runner
        .withPropertyValues("app.persistence.provider=MONGO")
        .run(
            context ->
                assertThat(context.getBean(PersistenceProperties.class).provider())
                    .isEqualTo(Provider.MONGO));
  }

  @Test
  void shouldFailFastWhenProviderIsInvalid() {
    runner
        .withPropertyValues("app.persistence.provider=mongoo")
        .run(
            context ->
                assertThat(context)
                    .hasFailed()
                    .getFailure()
                    .hasStackTraceContaining(BindException.class.getName()));
  }
}
