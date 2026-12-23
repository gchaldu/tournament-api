package com.example.app.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.example.app",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ErrorHandlingArchitectureTests {

    @ArchTest
    static final ArchRule EXCEPTIONS_EXTEND_A_BASE = classes()
            .that().resideInAPackage("..exception..")
            .should().beAssignableTo("com.example.app.shared.error.NotFoundException")
            .orShould().beAssignableTo("com.example.app.shared.error.BusinessRuleException");

    @ArchTest
    static final ArchRule EXCEPTIONS_LIVE_IN_EXCEPTION_PACKAGE = classes()
            .that().areAssignableTo("com.example.app.shared.error.NotFoundException")
            .or().areAssignableTo("com.example.app.shared.error.BusinessRuleException")
            .and().resideOutsideOfPackage("..shared.error..")
            .should().resideInAPackage("..exception..");

    @ArchTest
    static final ArchRule HANDLER_ONLY_KNOWS_THE_BASES = noClasses()
            .that().haveFullyQualifiedName("com.example.app.shared.error.GlobalExceptionHandler")
            .should().dependOnClassesThat().resideInAPackage("com.example.app..exception..");
}
