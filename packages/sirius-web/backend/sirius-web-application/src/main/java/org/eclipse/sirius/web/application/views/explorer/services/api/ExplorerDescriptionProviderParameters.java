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
package org.eclipse.sirius.web.application.views.explorer.services.api;

import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.collaborative.trees.api.IDeleteTreeItemHandler;
import org.eclipse.sirius.components.collaborative.trees.api.IRenameTreeItemHandler;
import org.eclipse.sirius.components.core.api.ILabelService;
import org.eclipse.sirius.web.application.views.explorer.services.ExplorerDescriptionProvider;
import org.springframework.stereotype.Service;

/**
 * Parameters for the {@link ExplorerDescriptionProvider}.
 *
 * @author pcdavid
 */
@Service
public record ExplorerDescriptionProviderParameters(
        IExplorerServices explorerServices,
        IExplorerElementsProvider explorerElementsProvider,
        IExplorerChildrenProvider explorerChildrenProvider,
        ILabelService labelService,
        IExplorerLabelService explorerLabelService,
        IExplorerDecoratorService explorerDecoratorService,
        List<IRenameTreeItemHandler> renameTreeItemHandlers,
        List<IDeleteTreeItemHandler> deleteTreeItemHandlers
) {

    public ExplorerDescriptionProviderParameters {
        Objects.requireNonNull(explorerServices);
        Objects.requireNonNull(explorerElementsProvider);
        Objects.requireNonNull(explorerChildrenProvider);
        Objects.requireNonNull(labelService);
        Objects.requireNonNull(explorerLabelService);
        Objects.requireNonNull(explorerDecoratorService);
        Objects.requireNonNull(renameTreeItemHandlers);
        Objects.requireNonNull(deleteTreeItemHandlers);
    }
}
