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
package org.eclipse.sirius.web.application.controllers.trees;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.assertj.core.groups.Tuple;
import org.eclipse.sirius.components.graphql.api.URLConstants;
import org.eclipse.sirius.web.AbstractIntegrationTests;
import org.eclipse.sirius.web.application.views.explorer.ExplorerEventInput;
import org.eclipse.sirius.web.application.views.explorer.services.ExplorerDescriptionProvider;
import org.eclipse.sirius.web.data.PapayaIdentifiers;
import org.eclipse.sirius.web.tests.data.GivenSiriusWebServer;
import org.eclipse.sirius.web.tests.services.api.IGivenInitialServerState;
import org.eclipse.sirius.web.tests.services.explorer.ExplorerEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.services.representation.RepresentationIdBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import net.minidev.json.JSONArray;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

/**
 * Integration tests of tree item decorators in the default Explorer.
 *
 * @author pcdavid
 */
@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ExplorerTreeItemDecoratorControllerTests extends AbstractIntegrationTests {

    @Autowired
    private IGivenInitialServerState givenInitialServerState;

    @Autowired
    private ExplorerEventSubscriptionRunner explorerEventSubscriptionRunner;

    @Autowired
    private RepresentationIdBuilder representationIdBuilder;

    @BeforeEach
    public void beforeEach() {
        this.givenInitialServerState.initialize();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a Papaya planning document, when it is collapsed, then it has no decorators or visible children")
    public void givenPapayaPlanningDocumentWhenItIsCollapsedThenItHasNoDecoratorsOrVisibleChildren() {
        StepVerifier.create(this.subscribe(List.of()))
                .consumeNextWith(payload -> {
                    var document = this.findPlanningDocument(payload);
                    assertThat(document.read("$.hasChildren", Boolean.class)).isTrue();
                    assertThat(document.read("$.children", List.class)).isEmpty();
                    assertThat(document.read("$.decorators", List.class)).isEmpty();
                })
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a Papaya planning project, when its tasks are displayed in the Explorer, then their decorators show completion and priority")
    public void givenPapayaPlanningProjectWhenItsTasksAreDisplayedInTheExplorerThenTheirDecoratorsShowCompletionAndPriority() {
        var expandedIds = List.of(PapayaIdentifiers.SIRIUS_WEB_PLANNING_DOCUMENT.toString(), PapayaIdentifiers.SIRIUS_WEB_PLANNING_PROJECT_OBJECT.toString());
        var completedIcon = URLConstants.IMAGE_BASE_PATH + "/icons/papaya/task-completed.svg";
        var priorityIcon = URLConstants.IMAGE_BASE_PATH + "/icons/papaya/task-priority.svg";
        StepVerifier.create(this.subscribe(expandedIds))
                .consumeNextWith(payload -> {
                    var document = this.findPlanningDocument(payload);
                    assertThat(this.getTaskDecorators(document, PapayaIdentifiers.FIRST_TASK_OBJECT))
                            .containsExactly(tuple(completedIcon, ""), tuple(priorityIcon, "P1"));
                    assertThat(this.getTaskDecorators(document, PapayaIdentifiers.ADD_ADDITIONAL_TESTS_TASK_OBJECT))
                            .containsExactly(tuple(priorityIcon, "P2"));
                })
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    private List<Tuple> getTaskDecorators(DocumentContext document, UUID taskId) {
        String path = "$.children[?(@.id == '%s')].children[?(@.id == '%s')].decorators[*]"
                .formatted(PapayaIdentifiers.SIRIUS_WEB_PLANNING_PROJECT_OBJECT, taskId);
        List<Map<String, Object>> decorators = document.read(path);
        return decorators.stream().map(decorator -> tuple(((JSONArray) decorator.get("iconURLs")).get(0), decorator.get("label"))).toList();
    }

    private Flux<Object> subscribe(List<String> expandedIds) {
        String representationId = this.representationIdBuilder.buildExplorerRepresentationId(ExplorerDescriptionProvider.DESCRIPTION_ID, expandedIds, List.of());
        var input = new ExplorerEventInput(UUID.randomUUID(), PapayaIdentifiers.PAPAYA_EDITING_CONTEXT_ID.toString(), representationId);
        return this.explorerEventSubscriptionRunner.runToSpecification(input).flux();
    }

    private DocumentContext findPlanningDocument(Object payload) {
        String documentPath = "$.data.explorerEvent.tree.children[?(@.id == '%s')]".formatted(PapayaIdentifiers.SIRIUS_WEB_PLANNING_DOCUMENT);
        List<Map<String, Object>> documents = JsonPath.read((String) payload, documentPath);
        assertThat(documents).hasSize(1);
        return JsonPath.parse(documents.getFirst());
    }
}
