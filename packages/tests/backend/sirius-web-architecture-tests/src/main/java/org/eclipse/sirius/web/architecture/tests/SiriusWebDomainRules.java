/*******************************************************************************
 * Copyright (c) 2026 Obeo.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *******************************************************************************/
package org.eclipse.sirius.web.architecture.tests;

import static com.tngtech.archunit.core.domain.JavaModifier.ABSTRACT;
import static com.tngtech.archunit.core.domain.JavaModifier.PUBLIC;
import static com.tngtech.archunit.core.domain.JavaModifier.STATIC;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import java.time.Instant;

import org.eclipse.sirius.components.annotations.RepositoryFragment;
import org.eclipse.sirius.components.events.ICause;
import org.eclipse.sirius.web.core.domain.AbstractValidatingAggregateRoot;
import org.eclipse.sirius.web.core.domain.events.IDomainEvent;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sirius Web domain rules.
 *
 * @author sbegaudeau
 */
public final class SiriusWebDomainRules {

    private static final String AGGREGATE_ROOT = "The aggregate root ";

    private SiriusWebDomainRules() {
        // Prevent instantiation
    }

    public static ArchRule domainEventsShouldBeRecordsAndEndWithEvent(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(IDomainEvent.class)
                .and()
                .areNotInterfaces()
                .should()
                .beRecords()
                .andShould()
                .haveSimpleNameEndingWith("Event")
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootsShouldResideInDomainPackages(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should()
                .resideInAPackage("..domain..")
                .allowEmptyShould(true);
    }

    public static ArchRule domainEventsShouldResideInEventsPackages(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(IDomainEvent.class)
                .should()
                .resideInAPackage("..events..")
                .allowEmptyShould(true);
    }

    public static ArchRule repositoriesShouldResideInRepositoriesPackages(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAnnotatedWith(Repository.class)
                .or()
                .resideInAPackage(packageName)
                .and()
                .areAnnotatedWith(RepositoryFragment.class)
                .should()
                .resideInAPackage("..repositories..")
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootsShouldImplementPersistable(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveModifier(ABSTRACT)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should()
                .beAssignableTo(Persistable.class)
                .allowEmptyShould(true);
    }

    public static ArchRule transactionalMethodsShouldOnlyBeDeclaredInApplicationPackages(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .should(haveTransactionalMethodsOnlyInApplicationPackages())
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootsShouldHavePersistenceAndCreationAuditFields(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveModifier(ABSTRACT)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should(havePersistenceAndCreationAuditFields())
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootsShouldNotDeclareSetterMethods(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveModifier(ABSTRACT)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should(notDeclareSetterMethods())
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootsShouldExposeBuilderEntryPoints(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveModifier(ABSTRACT)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should(haveBuilderEntryPoint())
                .allowEmptyShould(true);
    }

    public static ArchRule aggregateRootMutationMethodsShouldUseCauseAsFirstParameter(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areAssignableTo(AbstractValidatingAggregateRoot.class)
                .and()
                .doNotHaveModifier(ABSTRACT)
                .and()
                .doNotHaveFullyQualifiedName(AbstractValidatingAggregateRoot.class.getName())
                .should(haveCauseAsFirstParameterForMutationMethods())
                .allowEmptyShould(true);
    }

    public static ArchRule repositoriesShouldBeAnnotatedWithRepository(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areInterfaces()
                .and()
                .haveSimpleNameStartingWith("I")
                .and()
                .haveSimpleNameEndingWith("Repository")
                .should()
                .beAnnotatedWith(Repository.class)
                .allowEmptyShould(true);
    }

    public static ArchRule childEntitiesShouldNotDeclareSetterOrUpdateMethods(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .resideInAPackage("..domain..")
                .and()
                .areAnnotatedWith(Table.class)
                .and()
                .areNotAssignableTo(AbstractValidatingAggregateRoot.class)
                .should(notDeclareSetterOrUpdateMethods())
                .allowEmptyShould(true);
    }

    private static ArchCondition<JavaClass> haveTransactionalMethodsOnlyInApplicationPackages() {
        return new ArchCondition<>("only declare @Transactional methods in an application package") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean declaresTransactionalMethod = javaClass.isAnnotatedWith(Transactional.class)
                        || javaClass.getMethods().stream().anyMatch(javaMethod -> javaMethod.isAnnotatedWith(Transactional.class));
                boolean isInApplicationPackage = javaClass.getPackageName().contains(".application.");
                boolean satisfiesRule = !declaresTransactionalMethod || isInApplicationPackage;
                var message = "The class " + javaClass.getFullName() + " declares @Transactional methods but is not in an application package";
                events.add(new SimpleConditionEvent(javaClass, satisfiesRule, message));
            }
        };
    }

    private static ArchCondition<JavaClass> havePersistenceAndCreationAuditFields() {
        return new ArchCondition<>("be annotated with @Table and declare isNew and createdOn fields") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                if (javaClass.isEquivalentTo(AbstractValidatingAggregateRoot.class)) {
                    events.add(new SimpleConditionEvent(javaClass, true, "The base aggregate root is not an aggregate"));
                    return;
                }

                boolean hasTableAnnotation = javaClass.isAnnotatedWith(Table.class.getName());
                boolean hasFirstTransientIsNewField = hasFirstTransientIsNewField(javaClass);
                boolean hasCreatedOnField = hasInstantField(javaClass, "createdOn");
                boolean satisfiesRule = hasTableAnnotation && hasFirstTransientIsNewField && hasCreatedOnField;
                var message = AGGREGATE_ROOT + javaClass.getFullName() + " should be annotated with @Table and declare @Transient isNew first and a createdOn field";
                events.add(new SimpleConditionEvent(javaClass, satisfiesRule, message));
            }
        };
    }

    private static ArchCondition<JavaClass> notDeclareSetterMethods() {
        return new ArchCondition<>("not declare setter methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean doesNotDeclareSetterMethod = javaClass.getMethods().stream().noneMatch(javaMethod -> javaMethod.getName().startsWith("set"));
                var message = AGGREGATE_ROOT + javaClass.getFullName() + " should not declare setter methods";
                events.add(new SimpleConditionEvent(javaClass, doesNotDeclareSetterMethod, message));
            }
        };
    }

    private static ArchCondition<JavaClass> haveBuilderEntryPoint() {
        return new ArchCondition<>("expose a new<Aggregate> builder entry point") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean hasBuilderEntryPoint = javaClass.getMethods().stream()
                        .filter(javaMethod -> javaMethod.getOwner().equals(javaClass))
                        .anyMatch(javaMethod -> javaMethod.getName().equals("new" + javaClass.getSimpleName())
                                && javaMethod.getModifiers().contains(PUBLIC)
                                && javaMethod.getModifiers().contains(STATIC)
                                && javaMethod.getRawReturnType().getSimpleName().equals("Builder"));
                var message = AGGREGATE_ROOT + javaClass.getFullName() + " should expose a public static new" + javaClass.getSimpleName() + " method returning Builder";
                events.add(new SimpleConditionEvent(javaClass, hasBuilderEntryPoint, message));
            }
        };
    }

    private static ArchCondition<JavaClass> notDeclareSetterOrUpdateMethods() {
        return new ArchCondition<>("not declare setter or update methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean doesNotDeclareSetterOrUpdateMethod = javaClass.getMethods().stream()
                        .filter(javaMethod -> javaMethod.getOwner().equals(javaClass))
                        .noneMatch(javaMethod -> javaMethod.getName().startsWith("set") || javaMethod.getName().startsWith("update"));
                var message = "The child entity " + javaClass.getFullName() + " should not declare setter or update methods";
                events.add(new SimpleConditionEvent(javaClass, doesNotDeclareSetterOrUpdateMethod, message));
            }
        };
    }

    private static ArchCondition<JavaClass> haveCauseAsFirstParameterForMutationMethods() {
        return new ArchCondition<>("declare ICause as the first parameter of update and dispose methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean mutationMethodsUseCauseFirst = javaClass.getMethods().stream()
                        .filter(javaMethod -> javaMethod.getOwner().equals(javaClass))
                        .filter(javaMethod -> javaMethod.getName().startsWith("update") || javaMethod.getName().equals("dispose"))
                        .allMatch(SiriusWebDomainRules::hasCauseAsFirstParameter);
                var message = AGGREGATE_ROOT + javaClass.getFullName() + " should declare ICause as the first parameter of update and dispose methods";
                events.add(new SimpleConditionEvent(javaClass, mutationMethodsUseCauseFirst, message));
            }
        };
    }

    private static boolean hasInstantField(JavaClass javaClass, String fieldName) {
        return javaClass.getFields().stream()
                .anyMatch(javaField -> javaField.getName().equals(fieldName) && javaField.getRawType().getName().equals(Instant.class.getName()));
    }

    private static boolean hasFirstTransientIsNewField(JavaClass javaClass) {
        var declaredFields = javaClass.reflect().getDeclaredFields();
        return declaredFields.length > 0
                && declaredFields[0].getName().equals("isNew")
                && declaredFields[0].getType().getName().equals(boolean.class.getName())
                && java.util.Arrays.stream(declaredFields[0].getAnnotations())
                        .anyMatch(annotation -> annotation.annotationType().getName().equals(Transient.class.getName()));
    }

    private static boolean hasCauseAsFirstParameter(JavaMethod javaMethod) {
        return !javaMethod.getRawParameterTypes().isEmpty() && javaMethod.getRawParameterTypes().getFirst().isEquivalentTo(ICause.class);
    }
}
