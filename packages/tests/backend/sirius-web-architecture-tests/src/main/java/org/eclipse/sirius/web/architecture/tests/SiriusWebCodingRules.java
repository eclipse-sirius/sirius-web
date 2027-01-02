/*******************************************************************************
 * Copyright (c) 2026, 2027 Obeo.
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

import java.util.Optional;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import org.eclipse.sirius.components.annotations.RepositoryFragment;
import org.eclipse.sirius.components.core.api.IInput;
import org.eclipse.sirius.components.core.api.IPayload;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Sirius Web coding rules.
 *
 * @author sbegaudeau
 */
public final class SiriusWebCodingRules {

    private static final String TEST_CLASS_SUFFIX = "Tests";

    private SiriusWebCodingRules() {
        // Prevent instantiation
    }

    public static ArchRule inputAndPayloadImplementationsShouldBeRecords() {
        return ArchRuleDefinition.classes()
                .that()
                .areAssignableTo(IInput.class)
                .or()
                .areAssignableTo(IPayload.class)
                .and()
                .areNotInterfaces()
                .should()
                .beRecords()
                .allowEmptyShould(true);
    }

    public static ArchRule interfacesShouldRespectNamingConventions(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areInterfaces()
                .and()
                .areNotAnnotations()
                .and()
                .areNotAnnotatedWith(RepositoryFragment.class)
                .and()
                .haveSimpleNameNotEndingWith("package-info")
                .should()
                .haveSimpleNameStartingWith("I")
                .allowEmptyShould(true);
    }

    public static ArchRule abstractClassesShouldRespectNamingConventions(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areNotInterfaces()
                .and()
                .haveModifier(ABSTRACT)
                .should()
                .haveSimpleNameStartingWith("Abstract")
                .allowEmptyShould(true);
    }

    public static ArchRule classesShouldNotDependOnLombok(String packageName) {
        return ArchRuleDefinition.noClasses()
                .that()
                .resideInAPackage(packageName)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("lombok..")
                .allowEmptyShould(true);
    }

    public static ArchRule classesShouldNotUseProtectedOrPackagePrivateVisibility(String packageName) {
        return ArchRuleDefinition.noClasses()
                .that()
                .resideInAPackage(packageName)
                .and()
                .areNotAnonymousClasses()
                .and()
                .haveSimpleNameNotEndingWith("package-info")
                .should()
                .beProtected()
                .orShould()
                .bePackagePrivate()
                .allowEmptyShould(true);
    }

    public static ArchRule fieldsShouldNotUseProtectedOrPackagePrivateVisibility(String packageName) {
        return ArchRuleDefinition.noFields()
                .that()
                .areDeclaredInClassesThat()
                .areNotAnonymousClasses()
                .and()
                .areDeclaredInClassesThat()
                .resideInAPackage(packageName)
                .and()
                .areDeclaredInClassesThat()
                .haveSimpleNameNotEndingWith(TEST_CLASS_SUFFIX)
                .should()
                .beProtected()
                .orShould()
                .bePackagePrivate()
                .allowEmptyShould(true);
    }

    public static ArchRule fieldsShouldNotHaveOptionalType() {
        return ArchRuleDefinition.noFields()
                .that()
                .areDeclaredInClassesThat()
                .areNotInterfaces()
                .should()
                .haveRawType(Optional.class)
                .allowEmptyShould(true);
    }

    public static ArchRule methodsShouldNotUseProtectedOrPackagePrivateVisibility(String packageName) {
        return ArchRuleDefinition.noMethods()
                .that()
                .areDeclaredInClassesThat()
                .areNotAnonymousClasses()
                .and()
                .areDeclaredInClassesThat()
                .resideInAPackage(packageName)
                .and()
                .areDeclaredInClassesThat()
                .haveSimpleNameNotEndingWith(TEST_CLASS_SUFFIX)
                .should()
                .beProtected()
                .orShould()
                .bePackagePrivate()
                .allowEmptyShould(true);
    }

    public static ArchRule constructorsShouldNotUseProtectedOrPackagePrivateVisibility(String packageName) {
        return ArchRuleDefinition.noConstructors()
                .that()
                .areDeclaredInClassesThat()
                .areNotAnonymousClasses()
                .and()
                .areDeclaredInClassesThat()
                .resideInAPackage(packageName)
                .and()
                .areDeclaredInClassesThat()
                .haveSimpleNameNotEndingWith(TEST_CLASS_SUFFIX)
                .should()
                .beProtected()
                .orShould()
                .bePackagePrivate()
                .allowEmptyShould(true);
    }

    public static ArchRule classesShouldNotUseAutowired(String packageName) {
        return ArchRuleDefinition.noClasses()
                .that()
                .resideInAPackage(packageName)
                .and()
                .resideOutsideOfPackage("..tests..")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName(Autowired.class.getName())
                .allowEmptyShould(true);
    }

    public static ArchRule loggerFieldsShouldUseSlf4jAndBePrivateFinalAndLast(String packageName) {
        return ArchRuleDefinition.fields()
                .that()
                .areDeclaredInClassesThat()
                .resideInAPackage(packageName)
                .should(haveProperLoggerDeclaration())
                .allowEmptyShould(true);
    }

    public static ArchRule classesShouldNotUseLegacyLoggerMethods(String packageName) {
        return ArchRuleDefinition.classes()
                .that()
                .resideInAPackage(packageName)
                .should(notUseLegacyLoggerMethods())
                .allowEmptyShould(true);
    }

    private static ArchCondition<JavaField> haveProperLoggerDeclaration() {
        return new ArchCondition<>("declare logger fields as the last private final org.slf4j.Logger field") {
            @Override
            public void check(JavaField javaField, ConditionEvents events) {
                if (isLoggerField(javaField)) {
                    var field = javaField.reflect();
                    boolean usesSlf4j = field.getType().getName().equals("org.slf4j.Logger");
                    boolean isPrivateAndFinal = java.lang.reflect.Modifier.isPrivate(field.getModifiers()) && java.lang.reflect.Modifier.isFinal(field.getModifiers());
                    boolean isLastField = isLastDeclaredField(javaField);
                    boolean satisfiesRule = usesSlf4j && isPrivateAndFinal && isLastField;
                    var message = "The logger field " + javaField.getFullName() + " should be the last private final org.slf4j.Logger field";
                    events.add(new SimpleConditionEvent(javaField, satisfiesRule, message));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> notUseLegacyLoggerMethods() {
        return new ArchCondition<>("not call legacy Logger debug, error, info, warn, or isXxxEnabled methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean usesLegacyLoggerMethod = javaClass.getMethodCallsFromSelf().stream()
                        .anyMatch(methodCall -> methodCall.getTarget().getOwner().getName().equals("org.slf4j.Logger")
                                && isLegacyLoggerMethod(methodCall.getTarget().getName()));
                var message = "The class " + javaClass.getFullName()
                        + " should use the SLF4J fluent logging API instead of Logger debug, error, info, warn, or isXxxEnabled methods";
                events.add(new SimpleConditionEvent(javaClass, !usesLegacyLoggerMethod, message));
            }
        };
    }

    private static boolean isLegacyLoggerMethod(String methodName) {
        return switch (methodName) {
            case "debug", "error", "info", "warn" -> true;
            default -> methodName.matches("is[A-Z].*Enabled");
        };
    }

    private static boolean isLoggerField(JavaField javaField) {
        return javaField.getName().equals("logger") || javaField.getRawType().getSimpleName().equals("Logger");
    }

    private static boolean isLastDeclaredField(JavaField javaField) {
        var declaredFields = javaField.reflect().getDeclaringClass().getDeclaredFields();
        return declaredFields.length > 0 && declaredFields[declaredFields.length - 1].getName().equals(javaField.getName());
    }
}
