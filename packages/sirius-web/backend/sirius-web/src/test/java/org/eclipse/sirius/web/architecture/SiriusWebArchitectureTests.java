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
package org.eclipse.sirius.web.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.freeze.FreezingArchRule;

import org.eclipse.sirius.web.architecture.tests.SiriusWebCodingRules;
import org.eclipse.sirius.web.architecture.tests.SiriusWebDomainRules;
import org.eclipse.sirius.web.architecture.tests.SiriusWebGraphQLRules;
import org.eclipse.sirius.web.architecture.tests.SiriusWebTestingRules;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Used to validate Sirius Web coding rules.
 *
 * @author sbegaudeau
 */
public class SiriusWebArchitectureTests {

    private static final String SIRIUS_COMPONENTS_PACKAGE = "org.eclipse.sirius.components";

    private static final String SIRIUS_WEB_PACKAGE = "org.eclipse.sirius.web";

    private static final String SIRIUS_WEB = "org.eclipse.sirius.web..";

    @Test
    @DisplayName("Given Sirius Web and Sirius Components types, when we verify their coding rules, then all requirements are satisfied")
    public void givenSiriusWebAndSiriusComponentsTypesWhenWeVerifyTheirCodingRulesThenAllRequirementsAreSatisfied() {
        var classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);

        SiriusWebCodingRules.inputAndPayloadImplementationsShouldBeRecords().check(classes);
        SiriusWebCodingRules.interfacesShouldRespectNamingConventions(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.abstractClassesShouldRespectNamingConventions(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.classesShouldNotDependOnLombok(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.classesShouldNotUseProtectedOrPackagePrivateVisibility(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.fieldsShouldNotUseProtectedOrPackagePrivateVisibility(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.methodsShouldNotUseProtectedOrPackagePrivateVisibility(SIRIUS_WEB).check(classes);
        SiriusWebCodingRules.constructorsShouldNotUseProtectedOrPackagePrivateVisibility(SIRIUS_WEB).check(classes);
        FreezingArchRule.freeze(SiriusWebCodingRules.loggerFieldsShouldUseSlf4jAndBePrivateFinalAndLast(SIRIUS_WEB)).check(classes);
        SiriusWebCodingRules.classesShouldNotUseLegacyLoggerMethods(SIRIUS_WEB).check(classes);

        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);
        SiriusWebCodingRules.classesShouldNotUseAutowired(SIRIUS_WEB).check(classes);
    }

    @Test
    @DisplayName("Given Sirius Web and Sirius Components types, when we verify their GraphQL rules, then all requirements are satisfied")
    public void givenSiriusWebAndSiriusComponentsTypesWhenWeVerifyTheirGraphQLRulesThenAllRequirementsAreSatisfied() {
        var classes = new ClassFileImporter()
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);

        SiriusWebGraphQLRules.dataFetchersShouldHaveADataFetcherAnnotation().check(classes);
        SiriusWebGraphQLRules.dataFetcherAnnotatedClassesShouldImplementIDataFetcherWithFieldCoordinates().check(classes);
        SiriusWebGraphQLRules.dataFetchersShouldRespectNamingConventions().check(classes);
        SiriusWebGraphQLRules.dataFetchersShouldNotUseTransactional().check(classes);
        FreezingArchRule.freeze(SiriusWebGraphQLRules.dataFetchersShouldNotDependOnDomainServicesOrRepositories()).check(classes);
    }

    @Test
    @DisplayName("Given Sirius Web and Sirius Components types, when we verify their domain rules, then all requirements are satisfied")
    public void givenSiriusWebTypesWhenWeVerifyTheirDomainRulesThenAllRequirementsAreSatisfied() {
        var classes = new ClassFileImporter()
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);

        SiriusWebDomainRules.domainEventsShouldBeRecordsAndEndWithEvent(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootsShouldResideInDomainPackages(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.domainEventsShouldResideInEventsPackages(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.repositoriesShouldResideInRepositoriesPackages(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootsShouldImplementPersistable(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootsShouldHavePersistenceAndCreationAuditFields(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootsShouldNotDeclareSetterMethods(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootsShouldExposeBuilderEntryPoints(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.aggregateRootMutationMethodsShouldUseCauseAsFirstParameter(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.repositoriesShouldBeAnnotatedWithRepository(SIRIUS_WEB).check(classes);
        SiriusWebDomainRules.childEntitiesShouldNotDeclareSetterOrUpdateMethods(SIRIUS_WEB).check(classes);

        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);
        FreezingArchRule.freeze(SiriusWebDomainRules.transactionalMethodsShouldOnlyBeDeclaredInApplicationPackages(SIRIUS_WEB)).check(classes);
    }

    @Test
    @DisplayName("Given Sirius Web and Sirius Components test types, when we verify their testing rules, then no new violations are introduced")
    public void givenSiriusWebAndSiriusComponentsTestTypesWhenWeVerifyTheirTestingRulesThenNoNewViolationsAreIntroduced() {
        var classes = new ClassFileImporter()
                .importPackages(SIRIUS_WEB_PACKAGE, SIRIUS_COMPONENTS_PACKAGE);

        FreezingArchRule.freeze(SiriusWebTestingRules.testMethodsShouldHaveADisplayName()).check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testMethodDisplayNamesShouldFollowGivenWhenThenPattern()).check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testMethodNamesShouldFollowGivenWhenThenPattern()).check(classes);
        SiriusWebTestingRules.testClassesShouldNotDependOnJdbcTemplate().check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testClassesShouldNotUseMockito()).check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testMethodsShouldBePublic()).check(classes);
        SiriusWebTestingRules.testClassesShouldNotDependOnJUnit4().check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testClassesShouldNotUseJUnitJupiterAssertions()).check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testClassesShouldNotUseIGraphQLRequestor()).check(classes);
        FreezingArchRule.freeze(SiriusWebTestingRules.testClassesShouldNotUseNoOpServices()).check(classes);
    }
}
