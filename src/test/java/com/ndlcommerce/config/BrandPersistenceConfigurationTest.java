package com.ndlcommerce.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.ndlcommerce.adapters.out.persistence.jpa.brand.BrandJpaRepository;
import com.ndlcommerce.adapters.out.persistence.jpa.brand.BrandPersistenceAdapter;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class BrandPersistenceConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withUserConfiguration(PersistenceConfiguration.class)
          .withBean(BrandJpaRepository.class, () -> mock(BrandJpaRepository.class))
          .withBean(CurrentUserProvider.class, () -> mock(CurrentUserProvider.class));

  @Test
  void shouldRegisterJpaAdapterWhenProviderIsJpa() {
    runner
        .withPropertyValues("app.persistence.provider=jpa")
        .run(
            context -> {
              assertThat(context).hasSingleBean(BrandRepositoryPort.class);
              assertThat(context.getBean(BrandRepositoryPort.class))
                  .isInstanceOf(BrandPersistenceAdapter.class);
            });
  }
}
