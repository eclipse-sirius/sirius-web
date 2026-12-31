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
package org.eclipse.sirius.web.application.controllers.stylecustomizations;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;

import java.util.List;
import java.util.Map;

import org.eclipse.sirius.components.flow.starter.services.FlowStyleCustomizationDescriptionProvider;
import org.eclipse.sirius.web.AbstractIntegrationTests;
import org.eclipse.sirius.web.data.FlowIdentifier;
import org.eclipse.sirius.web.data.StudioIdentifiers;
import org.eclipse.sirius.web.tests.data.GivenSiriusWebServer;
import org.eclipse.sirius.web.tests.graphql.ProjectCapabilitiesQueryRunner;
import org.eclipse.sirius.web.tests.graphql.ProjectStyleCustomizationsAssert;
import org.eclipse.sirius.web.tests.graphql.ProjectStyleCustomizationsQueryRunner;
import org.eclipse.sirius.web.tests.services.api.IGivenInitialServerState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import graphql.relay.Relay;

/**
 * Integration tests for the project style customizations controller.
 *
 * @author gcoutable
 */
@Transactional
@SuppressWarnings("checkstyle:MultipleStringLiterals")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProjectStyleCustomizationsControllerIntegrationTests extends AbstractIntegrationTests {

    @Autowired
    private IGivenInitialServerState givenInitialServerState;

    @Autowired
    private ProjectStyleCustomizationsQueryRunner projectStyleCustomizationsQueryRunner;

    @Autowired
    private ProjectCapabilitiesQueryRunner projectCapabilitiesQueryRunner;

    @BeforeEach
    public void beforeEach() {
        this.givenInitialServerState.initialize();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a flow project, when its capabilities are queried, then updating style customizations is allowed by default")
    public void givenFlowProjectWhenItsCapabilitiesAreQueriedThenUpdatingStyleCustomizationsIsAllowedByDefault() {
        var result = this.projectCapabilitiesQueryRunner.run(Map.of("projectId", FlowIdentifier.PROJECT_ID, "tabIds", List.of()));

        boolean canUpdateStyleCustomizationsState = JsonPath.read(result.data(), "$.data.viewer.project.capabilities.canUpdateStyleCustomizationsState");
        assertThat(canUpdateStyleCustomizationsState).isTrue();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when the first customization is requested, then the first customization is returned")
    public void givenProjectStyleCustomizationsWhenTheFirstCustomizationIsRequestedThenTheFirstCustomizationIsReturned() {
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "first", 1);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNextPage()
                        .hasNonBlankStartCursor()
                        .hasNonBlankEndCursor()
                        .hasCount(1))
                .hasExactlyStyleCustomizationIds(FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_POWER_STATUS);
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when the last customization is requested, then the last customization is returned")
    public void givenProjectStyleCustomizationsWhenTheLastCustomizationIsRequestedThenTheLastCustomizationIsReturned() {
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "last", 1);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasPreviousPage()
                        .hasNoNextPage()
                        .hasNonBlankStartCursor()
                        .hasNonBlankEndCursor()
                        .hasCount(1))
                .hasExactlyStyleCustomizationIds(FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_STATUS);
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when first is zero, then the page is empty")
    public void givenProjectStyleCustomizationsWhenFirstIsZeroThenThePageIsEmpty() {
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "first", 0);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNoNextPage()
                        .hasBlankStartCursor()
                        .hasBlankEndCursor()
                        .hasCount(0))
                .hasExactlyStyleCustomizationIds();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when last is zero, then the page is empty")
    public void givenProjectStyleCustomizationsWhenLastIsZeroThenThePageIsEmpty() {
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "last", 0);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNoNextPage()
                        .hasBlankStartCursor()
                        .hasBlankEndCursor()
                        .hasCount(0))
                .hasExactlyStyleCustomizationIds();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when a valid after cursor is supplied, then the next customization is returned")
    public void givenProjectStyleCustomizationsWhenAValidAfterCursorIsSuppliedThenTheNextCustomizationIsReturned() {
        var cursorProjectId = new Relay().toGlobalId("StyleCustomization", FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_POWER_STATUS);
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "after", cursorProjectId);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasPreviousPage()
                        .hasNoNextPage()
                        .hasNonBlankStartCursor()
                        .hasNonBlankEndCursor()
                        .hasCount(1))
                .hasExactlyStyleCustomizationIds(FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_STATUS);
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when a valid before cursor is supplied, then the previous customization is returned")
    public void givenProjectStyleCustomizationsWhenAValidBeforeCursorIsSuppliedThenThePreviousCustomizationIsReturned() {
        var cursorProjectId = new Relay().toGlobalId("StyleCustomization", FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_STATUS);
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "before", cursorProjectId);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNextPage()
                        .hasNonBlankStartCursor()
                        .hasNonBlankEndCursor()
                        .hasCount(1))
                .hasExactlyStyleCustomizationIds(FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_POWER_STATUS);
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given project style customizations, when an invalid before cursor is supplied, then all customizations are returned")
    public void givenProjectStyleCustomizationsWhenAnInvalidBeforeCursorIsSuppliedThenAllCustomizationsAreReturned() {
        var cursorProjectId = new Relay().toGlobalId("StyleCustomization", "projectId");
        Map<String, Object> variables = Map.of("projectId", FlowIdentifier.PROJECT_ID, "before", cursorProjectId);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNoNextPage()
                        .hasNonBlankStartCursor()
                        .hasNonBlankEndCursor()
                        .hasCount(2))
                .hasExactlyStyleCustomizationIds(
                        FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_POWER_STATUS,
                        FlowStyleCustomizationDescriptionProvider.FLOW_STYLE_CUSTOMIZATION_STATUS);
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a studio project, when its style customizations are queried, then the result is empty")
    public void givenAStudioProjectWhenItsStyleCustomizationsAreQueriedThenTheResultIsEmpty() {
        Map<String, Object> variables = Map.of("projectId", StudioIdentifiers.SAMPLE_STUDIO_PROJECT);
        var result = this.projectStyleCustomizationsQueryRunner.run(variables);

        new ProjectStyleCustomizationsAssert(result)
                .hasNoErrors()
                .hasPageInfo(pageInfo -> pageInfo
                        .hasNoPreviousPage()
                        .hasNoNextPage()
                        .hasBlankStartCursor()
                        .hasBlankEndCursor()
                        .hasCount(0))
                .hasExactlyStyleCustomizationIds();
    }

}
