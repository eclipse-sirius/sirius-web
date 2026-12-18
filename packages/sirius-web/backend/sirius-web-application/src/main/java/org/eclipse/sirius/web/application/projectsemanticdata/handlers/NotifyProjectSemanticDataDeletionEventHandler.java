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
package org.eclipse.sirius.web.application.projectsemanticdata.handlers;

import java.util.Map;

import org.eclipse.sirius.components.collaborative.api.ChangeDescription;
import org.eclipse.sirius.components.collaborative.api.IEditingContextEventHandler;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IInput;
import org.eclipse.sirius.components.core.api.IPayload;
import org.eclipse.sirius.components.core.api.SuccessPayload;
import org.eclipse.sirius.web.application.projectsemanticdata.ProjectSemanticDataChangeKind;
import org.eclipse.sirius.web.application.projectsemanticdata.dto.NotifyProjectSemanticDataDeletionInput;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Sinks;

/**
 * Publishes project semantic data deletion on the editing context's event processing thread.
 *
 * @author frouene
 * @since v2026.12.0
 */
@Service
public class NotifyProjectSemanticDataDeletionEventHandler implements IEditingContextEventHandler {

    @Override
    public boolean canHandle(IEditingContext editingContext, IInput input) {
        return input instanceof NotifyProjectSemanticDataDeletionInput;
    }

    @Override
    public void handle(Sinks.One<IPayload> payloadSink, Sinks.Many<ChangeDescription> changeDescriptionSink, IEditingContext editingContext, IInput input) {
        if (input instanceof NotifyProjectSemanticDataDeletionInput notificationInput) {
            var event = notificationInput.event();
            changeDescriptionSink.tryEmitNext(new ChangeDescription(ProjectSemanticDataChangeKind.PROJECT_SEMANTIC_DATA_DELETION, editingContext.getId(), event, Map.of()));
            payloadSink.tryEmitValue(new SuccessPayload(input.id()));
        }
    }
}
