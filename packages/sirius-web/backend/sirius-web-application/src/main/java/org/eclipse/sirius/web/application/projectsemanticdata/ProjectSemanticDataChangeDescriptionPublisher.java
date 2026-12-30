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
package org.eclipse.sirius.web.application.projectsemanticdata;

import java.util.Objects;

import org.eclipse.sirius.components.core.api.ICausalityChainVisitor;
import org.eclipse.sirius.web.application.project.services.api.IProjectSubscriptions;
import org.eclipse.sirius.web.application.projectsemanticdata.dto.ProjectSemanticDataDeletionEventPayload;
import org.eclipse.sirius.web.application.projectsemanticdata.dto.ProjectSemanticDataRenamedEventPayload;
import org.eclipse.sirius.web.projects.domain.events.ProjectDeletedEvent;
import org.eclipse.sirius.web.projects.semanticdata.domain.events.ProjectSemanticDataDeletedEvent;
import org.eclipse.sirius.web.projects.semanticdata.domain.events.ProjectSemanticDataNameUpdatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Notifies connected clients after project semantic data changes have committed.
 *
 * @author frouene
 * @since v2027.2.0
 */
@Service
public class ProjectSemanticDataChangeDescriptionPublisher {

    private final IProjectSubscriptions projectSubscriptions;

    private final ICausalityChainVisitor causalityChainVisitor;

    public ProjectSemanticDataChangeDescriptionPublisher(IProjectSubscriptions projectSubscriptions, ICausalityChainVisitor causalityChainVisitor) {
        this.projectSubscriptions = Objects.requireNonNull(projectSubscriptions);
        this.causalityChainVisitor = Objects.requireNonNull(causalityChainVisitor);
    }

    @TransactionalEventListener
    public void onProjectSemanticDataDeletedEvent(ProjectSemanticDataDeletedEvent event) {
        if (this.causalityChainVisitor.findFirstCauseOfType(event.causedBy(), ProjectDeletedEvent.class).isEmpty()) {
            var editingContextId = event.projectSemanticData().getSemanticData().getId().toString();
            var payload = new ProjectSemanticDataDeletionEventPayload(event.id(), editingContextId);
            this.projectSubscriptions.emit(event.projectSemanticData().getProject().getId(), payload);
        }
    }

    @TransactionalEventListener
    public void onProjectSemanticDataNameUpdatedEvent(ProjectSemanticDataNameUpdatedEvent event) {
        var projectSemanticData = event.projectSemanticData();
        var editingContextId = projectSemanticData.getSemanticData().getId().toString();
        var payload = new ProjectSemanticDataRenamedEventPayload(event.id(), editingContextId, projectSemanticData.getName());
        this.projectSubscriptions.emit(projectSemanticData.getProject().getId(), payload);
    }
}
