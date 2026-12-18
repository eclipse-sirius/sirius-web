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
package org.eclipse.sirius.web.application.projectsemanticdata.dto;

import java.util.Objects;
import java.util.UUID;

import org.eclipse.sirius.components.core.api.IInput;
import org.eclipse.sirius.web.projects.semanticdata.domain.events.ProjectSemanticDataDeletedEvent;

/**
 * Internal input used to notify an editing context that its project semantic data was deleted.
 *
 * @author frouene
 * @since v2026.12.0
 */
public record NotifyProjectSemanticDataDeletionInput(UUID id, ProjectSemanticDataDeletedEvent event) implements IInput {

    public NotifyProjectSemanticDataDeletionInput {
        Objects.requireNonNull(id);
        Objects.requireNonNull(event);
    }
}
