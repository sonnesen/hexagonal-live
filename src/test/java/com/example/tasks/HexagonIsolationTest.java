package com.example.tasks;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Em um módulo só, o compilador não impede o hexágono de importar Spring
 * ou um adaptador. Este teste impede.
 */
@AnalyzeClasses(packages = "com.example.tasks", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonIsolationTest {

    /**
     * Lista do que é permitido, não do que é proibido: o hexágono só conhece a si
     * mesmo e o Java. Spring, JPA, Jackson, adaptadores e startup ficam todos de fora.
     */
    @ArchTest
    static final ArchRule hexagonDependsOnNothingOutside =
            classes().that().resideInAPackage("..hexagon..")
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage("..hexagon..", "java..");

    /** Adaptadores são independentes entre si: cada um só conhece o hexágono. */
    @ArchTest
    static final ArchRule adaptersDoNotDependOnEachOther =
            slices().matching("com.example.tasks.adapter.(*).(*)..")
                    .should().notDependOnEachOther();
}
