package com.escaperoom.arch;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@AnalyzeClasses(packages = "com.escaperoom", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule layerDependencyRule =
      layeredArchitecture()
          .consideringAllDependencies()
          .layer("Controller")
          .definedBy("..controller..")
          .layer("Service")
          .definedBy("..service..")
          .layer("Repository")
          .definedBy("..repository..")
          .layer("Domain")
          .definedBy("..domain..")
          .whereLayer("Controller")
          .mayNotBeAccessedByAnyLayer()
          .whereLayer("Service")
          .mayOnlyBeAccessedByLayers("Controller")
          .whereLayer("Repository")
          .mayOnlyBeAccessedByLayers("Service")
          .whereLayer("Domain")
          .mayOnlyBeAccessedByLayers("Controller", "Service", "Repository");

  @ArchTest
  static final ArchRule noCyclesRule =
      slices().matching("com.escaperoom.(*)..").should().beFreeOfCycles();

  @ArchTest
  static final ArchRule domainMustNotDependOnSpringAnnotations =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .and()
          .areAnnotatedWith(Entity.class)
          .should()
          .dependOnClassesThat()
          .areAnnotatedWith(Service.class);

  @ArchTest
  static final ArchRule repositoriesMustBeInterfaces =
      classes()
          .that()
          .areAnnotatedWith(Repository.class)
          .or()
          .resideInAPackage("..repository..")
          .and()
          .haveSimpleNameEndingWith("Repository")
          .should()
          .beInterfaces();

  @ArchTest
  static final ArchRule controllersMustNotCallRepositoriesDirectly =
      noClasses()
          .that()
          .areAnnotatedWith(RestController.class)
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..repository..");
}
