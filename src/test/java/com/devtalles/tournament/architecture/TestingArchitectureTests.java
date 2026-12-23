package com.devtalles.tournament.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

@AnalyzeClasses(
        packages = "com.devtalles.tournament",
        importOptions = ImportOption.OnlyIncludeTests.class
)
class TestingArchitectureTests {

    @ArchTest
    static final ArchRule SCENARIO_TESTS_LIVE_IN_FEATURE_PACKAGE = classes()
            .that().haveSimpleNameEndingWith("ScenarioTests")
            .should().resideInAPackage("com.devtalles.tournament.*");

    @ArchTest
    static final ArchRule SPRING_BOOT_TESTS_ARE_SCENARIO_TESTS = classes()
            .that().areAnnotatedWith(SpringBootTest.class)
            .and().resideOutsideOfPackage("com.devtalles.tournament")
            .should().haveSimpleNameEndingWith("ScenarioTests");

    @ArchTest
    static final ArchRule SCENARIO_TESTS_HAVE_DISPLAY_NAME = methods()
            .that().areAnnotatedWith(Test.class)
            .and().areDeclaredInClassesThat().haveSimpleNameEndingWith("ScenarioTests")
            .should().beAnnotatedWith(DisplayName.class);

    @ArchTest
    static final ArchRule SCENARIO_TESTS_CLEAN_THE_DATABASE = classes()
            .that().haveSimpleNameEndingWith("ScenarioTests")
            .should().beAnnotatedWith(Sql.class);

    @ArchTest
    static final ArchRule SCENARIO_TESTS_INJECT_BY_FIELD = constructors()
            .that().areDeclaredInClassesThat().haveSimpleNameEndingWith("ScenarioTests")
            .should().haveRawParameterTypes(DescribedPredicate.empty());
}
