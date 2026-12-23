package si.bonradar.poti.api;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "si.bonradar.poti")
class ArchitectureTest {

    @ArchTest
    static final ArchRule servicesIndependentOfApi = noClasses()
            .that().resideInAPackage("..services..")
            .should().dependOnClassesThat().resideInAPackage("..api..");

    @ArchTest
    static final ArchRule servicesWithoutJpa = noClasses()
            .that().resideInAPackage("..services..")
            .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");
}
