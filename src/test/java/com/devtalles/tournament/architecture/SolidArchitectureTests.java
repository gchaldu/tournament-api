package com.devtalles.tournament.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "com.devtalles.tournament",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class SolidArchitectureTests {

    @ArchTest
    static final ArchRule NO_UNSUPPORTED_OPERATIONS = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName("java.lang.UnsupportedOperationException");

    @ArchTest
    static final ArchRule FEATURES_ONLY_USE_OTHER_APIS = slices()
            .matching("com.devtalles.tournament.(*)..")
            .should().notDependOnEachOther()
            .ignoreDependency(alwaysTrue(), resideInAnyPackage("..api..", "..shared.."));

    @ArchTest
    static final ArchRule APIS_ARE_INTERFACES_OR_RECORDS = classes()
            .that().resideInAPackage("..api..")
            .should().beInterfaces().orShould().beRecords();
}
