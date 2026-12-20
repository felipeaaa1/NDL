package com.ndlcommerce.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;

@AnalyzeClasses(packages = "com.ndlcommerce", importOptions = ImportOption.DoNotIncludeTests.class)
public class HexagonalRulesTest {

  @ArchTest
  public static final ArchRule domain_should_not_depend_on_outer_layers =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..application..", "..adapters..", "..config..")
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
          .resideInAPackage("..adapters.out..")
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
  public static final ArchRule packages_should_be_free_of_cycles =
      slices()
          .matching("com.ndlcommerce.(*)..")
          .should()
          .beFreeOfCycles()
          .because(
              "cyclic package dependencies undermine independent layers and inward dependency flow");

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
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.in.web.AuthenticationController")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.in.web.UserController")
          .should()
          .resideInAPackage("..adapters.in.web..")
          .because("controllers belong to inbound web adapters");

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
          .doNotHaveFullyQualifiedName(
              "com.ndlcommerce.adapters.in.web.security.AuthorizationService")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.out.email.EmailService")
          .and()
          .doNotHaveFullyQualifiedName("com.ndlcommerce.adapters.in.web.security.TokenService")
          .should()
          .resideInAPackage("..application.service..")
          .because("use case services and interactors belong to application");

  @ArchTest
  public static final ArchRule adapter_slices_should_be_free_of_cycles =
      slices()
          .matching("com.ndlcommerce.adapters.(*)..")
          .should()
          .beFreeOfCycles()
          .because("adapter slices must not form cycles");

  @ArchTest
  public static final ArchRule legacy_packages_should_not_exist =
      noClasses()
          .should()
          .resideInAnyPackage("com.ndlcommerce.entity..", "com.ndlcommerce.useCase..")
          .because("entity and useCase were replaced by domain and application (Hexagonal)");

  @ArchTest
  public static final ArchRule onion_architecture_should_be_respected =
      onionArchitecture()
          .domainModels("..domain..")
          .applicationServices("..application..")
          .adapter("web", "..adapters.in..")
          .adapter("persistence", "..adapters.out.persistence..")
          .adapter("email", "..adapters.out.email..")
          .withOptionalLayers(true)
          // config is the composition root and may see every layer
          .ignoreDependency(resideInAPackage("..config.."), alwaysTrue());

  @ArchTest
  public static final ArchRule layers_should_be_respected =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer("Config")
          .definedBy("..config..")
          .layer("AdaptersIn")
          .definedBy("..adapters.in..")
          .layer("AdaptersOut")
          .definedBy("..adapters.out..")
          .layer("Application")
          .definedBy("..application..")
          .layer("Domain")
          .definedBy("..domain..")
          .whereLayer("Config")
          .mayNotBeAccessedByAnyLayer()
          .whereLayer("AdaptersIn")
          .mayOnlyBeAccessedByLayers("Config")
          .whereLayer("AdaptersOut")
          .mayOnlyBeAccessedByLayers("Config")
          .whereLayer("Application")
          .mayOnlyBeAccessedByLayers("AdaptersIn", "AdaptersOut", "Config")
          .whereLayer("Domain")
          .mayOnlyBeAccessedByLayers("Application", "AdaptersIn", "AdaptersOut", "Config");
}
