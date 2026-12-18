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
package org.eclipse.sirius.web.application.projectsemanticdata.listeners;

import java.util.Objects;

import org.eclipse.sirius.components.collaborative.api.IEditingContextEventProcessorRegistry;
import org.eclipse.sirius.components.core.api.ICausalityChainVisitor;
import org.eclipse.sirius.web.application.projectsemanticdata.dto.NotifyProjectSemanticDataDeletionInput;
import org.eclipse.sirius.web.projects.domain.events.ProjectDeletedEvent;
import org.eclipse.sirius.web.projects.semanticdata.domain.events.ProjectSemanticDataDeletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Notifies connected clients after project semantic data deletion has committed.
 *
 * @author frouene
 * @since v2026.12.0
 */
@Service
public class ProjectSemanticDataDeletionNotifier {

    private final IEditingContextEventProcessorRegistry editingContextEventProcessorRegistry;

    private final ICausalityChainVisitor causalityChainVisitor;

    private final Logger logger = LoggerFactory.getLogger(ProjectSemanticDataDeletionNotifier.class);

    public ProjectSemanticDataDeletionNotifier(IEditingContextEventProcessorRegistry editingContextEventProcessorRegistry, ICausalityChainVisitor causalityChainVisitor) {
        this.editingContextEventProcessorRegistry = Objects.requireNonNull(editingContextEventProcessorRegistry);
        this.causalityChainVisitor = Objects.requireNonNull(causalityChainVisitor);
    }

    @TransactionalEventListener
    public void onProjectSemanticDataDeletedEvent(ProjectSemanticDataDeletedEvent event) {
        var editingContextId = event.projectSemanticData().getSemanticData().getId().toString();
        if (this.causalityChainVisitor.findFirstCauseOfType(event.causedBy(), ProjectDeletedEvent.class).isEmpty()) {
            this.editingContextEventProcessorRegistry.getEditingContextEventProcessors().stream()
                    .filter(processor -> processor.getEditingContextId().equals(editingContextId))
                    .findFirst()
                    .ifPresent(processor -> {
                        var input = new NotifyProjectSemanticDataDeletionInput(event.id(), event);
                        // handle waits for the editing context executor, which may itself have initiated the deletion.
                        Mono.defer(() -> processor.handle(input))
                                .subscribeOn(Schedulers.boundedElastic())
                                .subscribe(payload -> {
                                }, throwable -> this.logger.atWarn()
                                        .setMessage("Failed to notify clients of project semantic data deletion")
                                        .setCause(throwable)
                                        .addKeyValue("projectId", event.projectSemanticData().getProject().getId())
                                        .addKeyValue("editingContextId", editingContextId)
                                        .log());
                    });
        }
    }
}
