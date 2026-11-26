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

    public static Builder newExplorerDescriptionProviderParameters() {
        return new Builder();
    }

    /**
     * The builder used to create the parameters.
     *
     * @author pcdavid
     */
    @SuppressWarnings("checkstyle:HiddenField")
    @org.eclipse.sirius.components.annotations.Builder
    public static final class Builder {

        private IExplorerServices explorerServices;

        private IExplorerElementsProvider explorerElementsProvider;

        private IExplorerChildrenProvider explorerChildrenProvider;

        private ILabelService labelService;

        private IExplorerLabelService explorerLabelService;

        private IExplorerDecoratorService explorerDecoratorService;

        private List<IRenameTreeItemHandler> renameTreeItemHandlers;

        private List<IDeleteTreeItemHandler> deleteTreeItemHandlers;

        private Builder() {
            // Prevent instantiation
        }

        public Builder explorerServices(IExplorerServices explorerServices) {
            this.explorerServices = Objects.requireNonNull(explorerServices);
            return this;
        }

        public Builder explorerElementsProvider(IExplorerElementsProvider explorerElementsProvider) {
            this.explorerElementsProvider = Objects.requireNonNull(explorerElementsProvider);
            return this;
        }

        public Builder explorerChildrenProvider(IExplorerChildrenProvider explorerChildrenProvider) {
            this.explorerChildrenProvider = Objects.requireNonNull(explorerChildrenProvider);
            return this;
        }

        public Builder labelService(ILabelService labelService) {
            this.labelService = Objects.requireNonNull(labelService);
            return this;
        }

        public Builder explorerLabelService(IExplorerLabelService explorerLabelService) {
            this.explorerLabelService = Objects.requireNonNull(explorerLabelService);
            return this;
        }

        public Builder explorerDecoratorService(IExplorerDecoratorService explorerDecoratorService) {
            this.explorerDecoratorService = Objects.requireNonNull(explorerDecoratorService);
            return this;
        }

        public Builder renameTreeItemHandlers(List<IRenameTreeItemHandler> renameTreeItemHandlers) {
            this.renameTreeItemHandlers = Objects.requireNonNull(renameTreeItemHandlers);
            return this;
        }

        public Builder deleteTreeItemHandlers(List<IDeleteTreeItemHandler> deleteTreeItemHandlers) {
            this.deleteTreeItemHandlers = Objects.requireNonNull(deleteTreeItemHandlers);
            return this;
        }

        public ExplorerDescriptionProviderParameters build() {
            return new ExplorerDescriptionProviderParameters(
                    this.explorerServices,
                    this.explorerElementsProvider,
                    this.explorerChildrenProvider,
                    this.labelService,
                    this.explorerLabelService,
                    this.explorerDecoratorService,
                    this.renameTreeItemHandlers,
                    this.deleteTreeItemHandlers
            );
        }
    }

}
