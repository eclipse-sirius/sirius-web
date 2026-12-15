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

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.params.ParameterizedTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Sirius Web testing rules.
 *
 * @author sbegaudeau
 */
public final class SiriusWebTestingRules {

    private SiriusWebTestingRules() {
        // Prevent instantiation
    }

    public static ArchRule testMethodsShouldHaveADisplayName() {
        return ArchRuleDefinition.methods()
                .that(areTestMethods())
                .should()
                .beAnnotatedWith(DisplayName.class)
                .allowEmptyShould(true);
    }

    public static ArchRule testMethodDisplayNamesShouldFollowGivenWhenThenPattern() {
        return ArchRuleDefinition.methods()
                .that(areTestMethods())
                .should(haveDisplayNameFollowingGivenWhenThenPattern())
                .allowEmptyShould(true);
    }

    public static ArchRule testMethodNamesShouldFollowGivenWhenThenPattern() {
        return ArchRuleDefinition.methods()
                .that(areTestMethods())
                .should(haveNameFollowingGivenWhenThenPattern())
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotDependOnJdbcTemplate() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat()
                .areAssignableTo(JdbcTemplate.class)
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotUseMockito() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.mockito..", "org.springframework.test.context.bean.override.mockito..")
                .allowEmptyShould(true);
    }

    public static ArchRule testMethodsShouldBePublic() {
        return ArchRuleDefinition.methods()
                .that(areTestMethods())
                .should()
                .bePublic()
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotDependOnJUnit4() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat(areJUnit4Classes())
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotUseJUnitJupiterAssertions() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.junit.jupiter.api.Assertions")
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotUseIGraphQLRequestor() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.eclipse.sirius.components.graphql.tests.api.IGraphQLRequestor")
                .allowEmptyShould(true);
    }

    public static ArchRule testClassesShouldNotUseNoOpServices() {
        return ArchRuleDefinition.noClasses()
                .that(areTestClasses())
                .should()
                .dependOnClassesThat()
                .haveSimpleName("NoOp")
                .allowEmptyShould(true);
    }

    private static DescribedPredicate<JavaClass> areTestClasses() {
        return new DescribedPredicate<>("are test classes") {
            @Override
            public boolean test(JavaClass javaClass) {
                return javaClass.getMethods().stream()
                        .anyMatch(areTestMethods());
            }
        };
    }

    private static DescribedPredicate<JavaMethod> areTestMethods() {
        return new DescribedPredicate<>("are @Test, @ParameterizedTest, @RepeatedTest, or @TestTemplate methods") {
            @Override
            public boolean test(JavaMethod javaMethod) {
                return javaMethod.tryGetAnnotationOfType(Test.class.getName()).isPresent()
                        || javaMethod.tryGetAnnotationOfType(ParameterizedTest.class.getName()).isPresent()
                        || javaMethod.tryGetAnnotationOfType(RepeatedTest.class.getName()).isPresent()
                        || javaMethod.tryGetAnnotationOfType(TestTemplate.class.getName()).isPresent();
            }
        };
    }

    private static DescribedPredicate<JavaClass> areJUnit4Classes() {
        return new DescribedPredicate<>("are JUnit 4 classes") {
            @Override
            public boolean test(JavaClass javaClass) {
                return javaClass.getName().startsWith("org.junit.") && !javaClass.getName().startsWith("org.junit.jupiter.");
            }
        };
    }

    private static ArchCondition<JavaMethod> haveDisplayNameFollowingGivenWhenThenPattern() {
        return new ArchCondition<>("have a display name following the Given, when, then pattern") {
            @Override
            public void check(JavaMethod javaMethod, ConditionEvents events) {
                var optionalDisplayName = javaMethod.tryGetAnnotationOfType(DisplayName.class.getName());
                boolean hasDisplayNameFollowingPattern = optionalDisplayName
                        .flatMap(displayName -> displayName.get("value"))
                        .map(Object::toString)
                        .map(value -> value.matches("Given .+, when .+, then .+"))
                        .orElse(false);
                var message = "The test method " + javaMethod.getFullName() + " should have a display name following the pattern 'Given INITIAL_STATE, when CHANGE_TO_TEST, then NEW_STATE'";
                events.add(new SimpleConditionEvent(javaMethod, hasDisplayNameFollowingPattern, message));
            }
        };
    }

    private static ArchCondition<JavaMethod> haveNameFollowingGivenWhenThenPattern() {
        return new ArchCondition<>("have a name following the givenWhenThen pattern") {
            @Override
            public void check(JavaMethod javaMethod, ConditionEvents events) {
                boolean hasNameFollowingPattern = javaMethod.getName().matches("given.+When.+Then.+");
                var message = "The test method " + javaMethod.getFullName() + " should have a name following the pattern 'givenInitialStateWhenChangeToTestThenNewState'";
                events.add(new SimpleConditionEvent(javaMethod, hasNameFollowingPattern, message));
            }
        };
    }
}
