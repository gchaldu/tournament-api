package com.devtalles.tournament.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.stereotype.Component;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

@AnalyzeClasses(
        packages = "com.devtalles.tournament",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class DtoMappingArchitectureTests {

    @ArchTest
    static final ArchRule DTOS_ARE_REQUEST_OR_RESPONSE_RECORDS = classes()
            .that().resideInAPackage("..dto..")
            .should().haveSimpleNameEndingWith("Request")
            .orShould().haveSimpleNameEndingWith("Response")
            .andShould().beRecords();

    @ArchTest
    static final ArchRule REQUESTS_HAVE_NO_ID = noFields()
            .that().areDeclaredInClassesThat().haveSimpleNameEndingWith("Request")
            .should().haveName("id");

    @ArchTest
    static final ArchRule ENTITIES_STAY_OUT_OF_DTOS_AND_CONTROLLERS = noClasses()
            .that().resideInAnyPackage("..dto..", "..controller..")
            .should().dependOnClassesThat().areAnnotatedWith(Entity.class);

    @ArchTest
    static final ArchRule MAPPERS_ARE_COMPONENTS_USED_BY_SERVICES = classes()
            .that().resideInAPackage("..mapper..")
            .should().beAnnotatedWith(Component.class)
            .andShould().onlyBeAccessed().byAnyPackage("..service..", "..mapper..");

    @ArchTest
    static final ArchRule APIS_EXPOSE_THEIR_OWN_RECORDS = noClasses()
            .that().resideInAPackage("..api..")
            .should().dependOnClassesThat().resideInAPackage("..dto..")
            .orShould().dependOnClassesThat().areAnnotatedWith(Entity.class);
}
