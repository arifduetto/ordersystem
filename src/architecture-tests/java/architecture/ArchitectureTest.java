package architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.Architectures;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.ValueObject;

@AnalyzeClasses(packages = "com.example.ordersystem")
public class ArchitectureTest {

    @ArchTest
    static final ArchRule domainShouldNotDependOnSpringOrJPA =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule entitiesMustBeInsideAggregates =
            classes().that().areAnnotatedWith(Entity.class)
                    .should().resideInAPackage("..domain.model..");

    @ArchTest
    static final ArchRule valueObjectsMustNotDependOnSpring =
            classes().that().areAnnotatedWith(ValueObject.class)
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage(
                            "java..",
                            "com.example.ordersystem..",
                            "org.jmolecules..");

    @ArchTest
    static final ArchRule aggregatesMustHaveIdValueObject =
            classes().that().areAnnotatedWith(AggregateRoot.class)
                    .should(haveAnIdThatIsAValueObject());

    @ArchTest
    static final Architectures.LayeredArchitecture hexagonalArchitecture =
            Architectures.layeredArchitecture().consideringOnlyDependenciesInLayers()
            // Layer definitions
            .layer("Domain").definedBy("com.example.ordersystem.domain..")
            .layer("Application").definedBy("com.example.ordersystem.application..")
            .layer("Infrastructure").definedBy("com.example.ordersystem.infrastructure..")

            // Access rules
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure")
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule servicesShouldResideInApplication =
            classes().that().areAnnotatedWith(org.jmolecules.ddd.annotation.Service.class)
                    .should().resideInAPackage("..application..");

    @ArchTest
    static final ArchRule domainRepositoriesShouldResideInDomain =
            classes().that().areAnnotatedWith(org.jmolecules.ddd.annotation.Repository.class)
                    .and().areInterfaces()
                    .should().resideInAPackage("..domain..");

    @ArchTest
    static final ArchRule infraRepositoriesShouldResideInInfrastructure =
            classes().that().areAnnotatedWith(org.jmolecules.ddd.annotation.Repository.class)
                    .and().areNotInterfaces()
                    .should().resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule controllersShouldResideInInfrastructureRest =
            classes().that().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                    .should().resideInAPackage("..infrastructure.rest..");

    @ArchTest
    static final ArchRule noServicesOutsideApplication =
            noClasses().that().resideOutsideOfPackage("..application..")
                    .should().beAnnotatedWith(org.jmolecules.ddd.annotation.Service.class);

    @ArchTest
    static final ArchRule noRepositoriesOutsideDomainOrInfrastructure =
            noClasses().that().resideOutsideOfPackages("..domain..", "..infrastructure..")
                    .should().beAnnotatedWith(org.jmolecules.ddd.annotation.Repository.class);

    private static ArchCondition<JavaClass> haveAnIdThatIsAValueObject() {
        return new ArchCondition<>("have an ID field of type annotated with @ValueObject") {
            @Override
            public void check(JavaClass aggregate, ConditionEvents events) {
                boolean ok = aggregate.getAllFields().stream()
                        .map(JavaField::getRawType)
                        .anyMatch(type -> type.isAnnotatedWith(ValueObject.class));

                if (!ok) {
                    events.add(SimpleConditionEvent.violated(
                            aggregate,
                            aggregate.getName() + " has no ID field of type @ValueObject"
                    ));
                }
            }
        };
    }
}

