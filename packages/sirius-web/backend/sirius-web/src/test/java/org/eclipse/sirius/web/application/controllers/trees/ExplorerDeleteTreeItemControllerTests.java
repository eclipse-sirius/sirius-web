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
import static org.eclipse.sirius.components.trees.tests.TreeEventPayloadConsumer.assertRefreshedTreeThat;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.eclipse.sirius.components.collaborative.trees.services.api.ITreeQueryService;
import org.eclipse.sirius.components.core.api.IFeedbackMessageService;
import org.eclipse.sirius.components.representations.Message;
import org.eclipse.sirius.components.representations.MessageLevel;
import org.eclipse.sirius.web.AbstractIntegrationTests;
import org.eclipse.sirius.web.application.views.explorer.ExplorerEventInput;
import org.eclipse.sirius.web.application.views.explorer.services.ExplorerDescriptionProvider;
import org.eclipse.sirius.web.data.StudioIdentifiers;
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

import reactor.test.StepVerifier;

/**
 * Integration tests of feedback returned when deleting semantic objects from the explorer.
 *
 * @author frouene
 * @since v2026.12.0
 */
@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ExplorerDeleteTreeItemControllerTests extends AbstractIntegrationTests {

    @Autowired
    private IGivenInitialServerState givenInitialServerState;

    @Autowired
    private ExplorerEventSubscriptionRunner treeEventSubscriptionRunner;

    @Autowired
    private RepresentationIdBuilder representationIdBuilder;

    @Autowired
    private DeleteTreeItemExecutor deleteTreeItemExecutor;

    @Autowired
    private ITreeQueryService treeQueryService;

    @Autowired
    private IFeedbackMessageService feedbackMessageService;

    @BeforeEach
    public void beforeEach() {
        this.givenInitialServerState.initialize();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given an explorer, when deletion emits no feedback, then the element is removed and the payload contains no messages")
    public void givenAnExplorerWhenDeletionEmitsNoFeedbackThenTheElementIsRemovedAndThePayloadContainsNoMessages() {
        var representationId = this.getExplorerRepresentationId();
        var input = new ExplorerEventInput(UUID.randomUUID(), StudioIdentifiers.SAMPLE_STUDIO_EDITING_CONTEXT_ID, representationId);
        var flux = this.treeEventSubscriptionRunner.run(input).flux();

        StepVerifier.create(flux)
                .consumeNextWith(assertRefreshedTreeThat(tree -> assertThat(this.treeQueryService.findTreeItem(tree, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT.toString())).isPresent()))
                .then(() -> this.deleteTreeItemExecutor.execute(StudioIdentifiers.SAMPLE_STUDIO_EDITING_CONTEXT_ID, representationId, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT)
                        .isSuccess().hasMessages())
                .consumeNextWith(assertRefreshedTreeThat(tree -> assertThat(this.treeQueryService.findTreeItem(tree, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT.toString())).isEmpty()))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given an explorer with a feedback message, when an element is deleted, then the success payload contains the message")
    public void givenAnExplorerWithAFeedbackMessageWhenAnElementIsDeletedThenTheSuccessPayloadContainsTheMessage() {
        var representationId = this.getExplorerRepresentationId();
        var input = new ExplorerEventInput(UUID.randomUUID(), StudioIdentifiers.SAMPLE_STUDIO_EDITING_CONTEXT_ID, representationId);
        var flux = this.treeEventSubscriptionRunner.run(input).flux();
        var warning = new Message("Deletion warning", MessageLevel.WARNING);

        StepVerifier.create(flux)
                .consumeNextWith(assertRefreshedTreeThat(tree -> assertThat(this.treeQueryService.findTreeItem(tree, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT.toString())).isPresent()))
                .then(() -> {
                    this.feedbackMessageService.addFeedbackMessage(warning);
                    this.deleteTreeItemExecutor.execute(StudioIdentifiers.SAMPLE_STUDIO_EDITING_CONTEXT_ID, representationId, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT)
                            .isSuccess().hasMessages(warning);
                })
                .consumeNextWith(assertRefreshedTreeThat(tree -> assertThat(this.treeQueryService.findTreeItem(tree, StudioIdentifiers.DESCRIPTION_ATTRIBUTE_OBJECT.toString())).isEmpty()))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    private String getExplorerRepresentationId() {
        var expandedIds = List.of(StudioIdentifiers.DOMAIN_DOCUMENT.toString(), StudioIdentifiers.DOMAIN_OBJECT.toString(),
                StudioIdentifiers.ROOT_ENTITY_OBJECT.toString(), StudioIdentifiers.NAMED_ELEMENT_ENTITY_OBJECT.toString());
        return this.representationIdBuilder.buildExplorerRepresentationId(ExplorerDescriptionProvider.DESCRIPTION_ID, expandedIds, List.of());
    }
}
