/*******************************************************************************
 * Copyright (c) 2025, 2026 Obeo.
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

import java.util.UUID;

import org.eclipse.sirius.components.collaborative.api.ChangeDescription;
import org.eclipse.sirius.components.collaborative.editingcontext.api.IChangeDescriptionConsumer;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IPayload;
import org.eclipse.sirius.components.events.ICause;
import org.eclipse.sirius.web.application.projectsemanticdata.dto.ProjectSemanticDataDeletionEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Sinks;

/**
 * Used to publish to the services subscribed to the events of the editing context some data from the change descriptions.
 *
 * @author sbegaudeau
 * @since v2025.10.0
 */
@Service
public class ProjectSemanticDataChangeDescriptionPublisher implements IChangeDescriptionConsumer {

    private final Logger logger = LoggerFactory.getLogger(ProjectSemanticDataChangeDescriptionPublisher.class);

    @Override
    public void preAccept(Sinks.Many<IPayload> payloadSink, Sinks.Many<Boolean> canBeDisposedSink, IEditingContext editingContext, ChangeDescription changeDescription) {
        if (payloadSink.currentSubscriberCount() > 0) {
            ICause cause = changeDescription.getCause();
            UUID correlationId = cause.id();

            if (ProjectSemanticDataChangeKind.PROJECT_SEMANTIC_DATA_DELETION.equals(changeDescription.getKind())) {
                Sinks.EmitResult emitResult = payloadSink.tryEmitNext(new ProjectSemanticDataDeletionEventPayload(correlationId));
                if (emitResult.isFailure()) {
                    this.logger.atWarn()
                            .setMessage("An error has occurred while emitting a ProjectSemanticDataDeletionEventPayload: {}")
                            .addArgument(emitResult)
                            .log();
                }
            }
        }
    }
}
