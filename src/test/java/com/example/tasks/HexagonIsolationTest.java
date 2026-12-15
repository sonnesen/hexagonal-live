package com.example.tasks;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Em um módulo só, o compilador não impede o hexágono de importar Spring
 * ou um adaptador. Este teste impede.
 */
@AnalyzeClasses(packages = "com.example.tasks", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonIsolationTest {

    @ArchTest
    static final ArchRule hexagonDependsOnNothingOutside =
            noClasses().that().resideInAPackage("..hexagon..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..",
                                        "jakarta.persistence..",
                                        "..adapter..",
                                        "..startup..");

    /** Adaptadores são independentes entre si: cada um só conhece o hexágono. */
    @ArchTest
    static final ArchRule adaptersDoNotDependOnEachOther =
            slices().matching("com.example.tasks.adapter.(*).(*)..")
                    .should().notDependOnEachOther();
}
