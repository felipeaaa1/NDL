package com.ndlcommerce.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.freeze.FreezingArchRule;
import jakarta.persistence.Entity;

@AnalyzeClasses(packages = "com.ndlcommerce", importOptions = ImportOption.DoNotIncludeTests.class)
public class HexagonalRulesTest {

  @ArchTest
  public static final ArchRule current_use_cases_should_not_depend_on_adapters =
      FreezingArchRule.freeze(
          noClasses()
              .that()
              .resideInAPackage("..useCase..")
              .should()
              .dependOnClassesThat()
              .resideInAPackage("..adapters..")
              .because("application use cases must not depend on infrastructure adapters"));

  @ArchTest
  public static final ArchRule current_use_cases_should_not_depend_on_config =
      FreezingArchRule.freeze(
          noClasses()
              .that()
              .resideInAPackage("..useCase..")
              .should()
              .dependOnClassesThat()
              .resideInAPackage("..config..")
              .because(
                  "configuration may wire application components, but application must not depend on configuration"));

  @ArchTest
  public static final ArchRule current_request_dtos_should_not_depend_on_jakarta =
      FreezingArchRule.freeze(
          noClasses()
              .that()
              .resideInAPackage("..useCase.request..")
              .should()
              .dependOnClassesThat()
              .resideInAPackage("jakarta..")
              .because("request DTOs in the application layer should be framework agnostic"));

  @ArchTest
  public static final ArchRule current_use_case_ports_should_be_interfaces =
      classes()
          .that()
          .resideInAPackage("..useCase.interfaces..")
          .should()
          .beInterfaces()
          .because("use case boundaries and gateways define contracts, not implementations");

  @ArchTest
  public static final ArchRule current_web_adapters_should_not_depend_on_persistence_adapters =
      noClasses()
          .that()
          .resideInAPackage("..adapters.web..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters.persistence..", "..adapters.out..")
          .because("web adapters must call application boundaries instead of persistence directly");

  // Strict (not frozen, not allowEmpty): domain was migrated in T1-06 and must never be empty.
  @ArchTest
  public static final ArchRule domain_should_not_depend_on_outer_layers =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..application..", "..useCase..", "..adapters..", "..config..")
          .because("the domain is the innermost layer and must not depend on outer layers");

  @ArchTest
  public static final ArchRule domain_should_not_depend_on_frameworks =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("jakarta..", "org.springframework..", "com.fasterxml.jackson..")
          .because(
              "the domain must not depend on framework, persistence, or serialization details");

  // Migrated packages are strict; legacy rules above remain active during the migration.
  @ArchTest
  public static final ArchRule target_application_should_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapters..")
          .because(
              "application policies and ports must remain independent of delivery and persistence adapters");

  @ArchTest
  public static final ArchRule target_application_should_not_depend_on_config_or_frameworks =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..config..", "jakarta..", "org.springframework..")
          .because(
              "application logic should remain framework independent; configuration belongs at the boundary");

  @ArchTest
  public static final ArchRule target_inbound_adapters_should_not_depend_on_outbound_adapters =
      noClasses()
          .that()
          .resideInAPackage("..adapters.in..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters.out..", "..adapters.persistence..")
          .because(
              "inbound adapters must use application ports rather than bypassing them for outbound adapters");

  @ArchTest
  public static final ArchRule target_application_ports_should_be_interfaces =
      classes()
          .that()
          .resideInAPackage("..application.port..")
          .should()
          .beInterfaces()
          .because("application ports describe contracts implemented by use cases and adapters");

  @ArchTest
  public static final ArchRule current_packages_should_be_free_of_cycles =
      FreezingArchRule.freeze(
          slices()
              .matching("com.ndlcommerce.(*)..")
              .should()
              .beFreeOfCycles()
              .because(
                  "cyclic package dependencies undermine independent layers and inward dependency flow"));

  @ArchTest
  public static final ArchRule target_outbound_adapters_should_not_depend_on_inbound_adapters =
      noClasses()
          .that()
          .resideInAPackage("..adapters.out..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapters.in..")
          .because("outbound adapters must not depend on HTTP adapters");

  @ArchTest
  public static final ArchRule controller_must_be_in_web_package =
      classes()
          .that()
          .haveSimpleNameEndingWith("Controller")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.AuthenticationController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.CategoryController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.CustomerController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.ProductController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.ProductSkuController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.web.UserController")
          .should()
          .resideInAPackage("..adapters.in.web..")
          .because(
              "new and migrated controllers belong to inbound web; named legacy exceptions remain");

  @ArchTest
  public static final ArchRule persistence_adapters_should_reside_in_outbound =
      classes()
          .that()
          .haveSimpleNameEndingWith("PersistenceAdapter")
          .should()
          .resideInAPackage("..adapters.out..")
          .because("persistence implementations belong to outbound adapters");

  @ArchTest
  public static final ArchRule jpa_entities_should_be_annotated =
      classes()
          .that()
          .haveSimpleNameEndingWith("JpaEntity")
          .should()
          .beAnnotatedWith(Entity.class)
          .because("JPA entities must explicitly declare their persistence mapping");

  @ArchTest
  public static final ArchRule migrated_services_should_reside_in_application_service =
      classes()
          .that()
          .haveSimpleNameEndingWith("Service")
          .or()
          .haveSimpleNameEndingWith("Interactor")
          .and()
          .resideOutsideOfPackage("..useCase..")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.config.AuthorizationService")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.config.EmailService")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.config.TokenService")
          .should()
          .resideInAPackage("..application.service..")
          .because("migrated services and interactors belong to application, not adapters");

  @ArchTest
  public static final ArchRule adapter_slices_should_be_free_of_cycles =
      slices()
          .matching("com.ndlcommerce.adapters.(*)..")
          .should()
          .beFreeOfCycles()
          .because("adapter slices must not form cycles; global legacy cycles remain frozen");
}
