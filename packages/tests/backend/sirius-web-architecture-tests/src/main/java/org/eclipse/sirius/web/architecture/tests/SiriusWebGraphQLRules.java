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

import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import java.text.MessageFormat;
import java.util.Optional;

import org.eclipse.sirius.components.annotations.spring.graphql.MutationDataFetcher;
import org.eclipse.sirius.components.annotations.spring.graphql.QueryDataFetcher;
import org.eclipse.sirius.components.annotations.spring.graphql.SubscriptionDataFetcher;
import org.eclipse.sirius.components.graphql.api.IDataFetcherWithFieldCoordinates;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sirius Web GraphQL rules.
 *
 * @author sbegaudeau
 */
public final class SiriusWebGraphQLRules {

    private SiriusWebGraphQLRules() {
        // Prevent instantiation
    }

    public static ArchRule dataFetchersShouldHaveADataFetcherAnnotation() {
        return ArchRuleDefinition.classes()
                .that()
                .areAssignableTo(IDataFetcherWithFieldCoordinates.class)
                .and()
                .areNotInterfaces()
                .should(haveDataFetcherAnnotation())
                .allowEmptyShould(true);
    }

    public static ArchRule dataFetcherAnnotatedClassesShouldImplementIDataFetcherWithFieldCoordinates() {
        return ArchRuleDefinition.classes()
                .that()
                .areAnnotatedWith(QueryDataFetcher.class)
                .or()
                .areAnnotatedWith(MutationDataFetcher.class)
                .or()
                .areAnnotatedWith(SubscriptionDataFetcher.class)
                .should()
                .beAssignableTo(IDataFetcherWithFieldCoordinates.class)
                .allowEmptyShould(true);
    }

    public static ArchRule dataFetchersShouldRespectNamingConventions() {
        return ArchRuleDefinition.classes()
                .that()
                .areAssignableTo(IDataFetcherWithFieldCoordinates.class)
                .and()
                .areNotInterfaces()
                .should(nameMatchesTypeFieldDataFetcher())
                .allowEmptyShould(true);
    }

    public static ArchRule dataFetchersShouldNotUseTransactional() {
        return ArchRuleDefinition.classes()
                .that()
                .areAssignableTo(IDataFetcherWithFieldCoordinates.class)
                .and()
                .areNotInterfaces()
                .should(notUseTransactional())
                .allowEmptyShould(true);
    }

    public static ArchRule dataFetchersShouldNotDependOnDomainServicesOrRepositories() {
        return ArchRuleDefinition.classes()
                .that()
                .areAssignableTo(IDataFetcherWithFieldCoordinates.class)
                .should(notDependOnDomainServicesOtherThanMessageServicesOrRepositories())
                .allowEmptyShould(true);
    }
    
    private static ArchCondition<JavaClass> haveDataFetcherAnnotation() {
        return new ArchCondition<>("have a data fetcher annotation") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                var optionalDataFetcherAnnotation = SiriusWebGraphQLRules.getDataFetcherAnnotation(javaClass);
                var pattern = "The data fetcher class {0} should have a data fetcher annotation among: QueryDataFetcher, MutationDataFetcher, SubscriptionDataFetcher";
                String message = MessageFormat.format(pattern, javaClass.getSimpleName());
                events.add(new SimpleConditionEvent(javaClass, optionalDataFetcherAnnotation.isPresent(), message));
            }
        };
    }

    private static ArchCondition<JavaClass> notDependOnDomainServicesOtherThanMessageServicesOrRepositories() {
        return new ArchCondition<>("not depend on domain services other than MessageService or repositories") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                javaClass.getDirectDependenciesFromSelf().stream()
                        .filter(dependency -> isDomainServiceOtherThanMessageServiceOrRepository(dependency.getTargetClass()))
                        .forEach(dependency -> {
                            var message = "The data fetcher class " + javaClass.getFullName() + " should not depend on " + dependency.getTargetClass().getFullName();
                            events.add(new SimpleConditionEvent(javaClass, false, message));
                        });
            }
        };
    }

    private static boolean isDomainServiceOtherThanMessageServiceOrRepository(JavaClass javaClass) {
        var packageName = javaClass.getPackageName();
        boolean isRepository = packageName.endsWith(".repositories") || packageName.contains(".repositories.");
        boolean isDomainService = packageName.contains(".domain.") && packageName.contains(".services.");
        return isRepository || isDomainService && !javaClass.getSimpleName().endsWith("MessageService");
    }

    private static ArchCondition<JavaClass> notUseTransactional() {
        return new ArchCondition<>("not be annotated with @Transactional or declare @Transactional methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean usesTransactional = javaClass.isAnnotatedWith(Transactional.class)
                        || javaClass.getMethods().stream().anyMatch(javaMethod -> javaMethod.isAnnotatedWith(Transactional.class));
                var message = "The data fetcher class " + javaClass.getFullName() + " should not use @Transactional";
                events.add(new SimpleConditionEvent(javaClass, !usesTransactional, message));
            }
        };
    }

    private static ArchCondition<JavaClass> nameMatchesTypeFieldDataFetcher() {
        return new ArchCondition<>("name matches TypeFieldDataFetcher") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                var optionalDataFetcherAnnotation = SiriusWebGraphQLRules.getDataFetcherAnnotation(javaClass);
                boolean hasCorrectName = true;
                var expectedName = javaClass.getSimpleName();

                if (optionalDataFetcherAnnotation.isPresent()) {
                    var dataFetcherAnnotation = optionalDataFetcherAnnotation.get();
                    var type = dataFetcherAnnotation.get("type").orElse("").toString();
                    var field = dataFetcherAnnotation.get("field").orElse("").toString();
                    if (field.length() > 0) {
                        field = field.substring(0, 1).toUpperCase() + field.substring(1, field.length());
                    }

                    expectedName = MessageFormat.format("{0}{1}DataFetcher", type, field);
                    hasCorrectName = javaClass.getSimpleName().equals(expectedName);
                }
                var pattern = "The data fetcher class {0} should have a name matching ''<Type><Field>DataFetcher'': expecting ''{1}''";
                String message = MessageFormat.format(pattern, javaClass.getSimpleName(), expectedName);
                events.add(new SimpleConditionEvent(javaClass, hasCorrectName, message));
            }
        };
    }

    private static Optional<JavaAnnotation<JavaClass>> getDataFetcherAnnotation(JavaClass javaClass) {
        return javaClass.tryGetAnnotationOfType(QueryDataFetcher.class.getTypeName())
                .or(() -> javaClass.tryGetAnnotationOfType(MutationDataFetcher.class.getTypeName()))
                .or(() -> javaClass.tryGetAnnotationOfType(SubscriptionDataFetcher.class.getTypeName()));
    }
}
