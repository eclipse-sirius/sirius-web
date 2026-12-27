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
package org.eclipse.sirius.web.application.views.explorer.services;

import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.ILabelService;
import org.eclipse.sirius.components.core.api.labels.StyledString;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.trees.TreeItemDecorator;
import org.eclipse.sirius.components.trees.description.TreeDescription;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerDecoratorService;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerRenderingDescriptionProvider;
import org.springframework.stereotype.Service;

/**
 * Configures the labels, icons and decorators of the explorer description.
 *
 * @author frouene
 * @since v2026.12.0
 */
@Service
public class ExplorerRenderingDescriptionProvider implements IExplorerRenderingDescriptionProvider {

    private final ILabelService labelService;

    private final IExplorerDecoratorService explorerDecoratorService;

    public ExplorerRenderingDescriptionProvider(ILabelService labelService, IExplorerDecoratorService explorerDecoratorService) {
        this.labelService = Objects.requireNonNull(labelService);
        this.explorerDecoratorService = Objects.requireNonNull(explorerDecoratorService);
    }

    @Override
    public void configure(TreeDescription.Builder builder, IEditingContext editingContext) {
        builder.labelProvider(this::getLabel)
                .treeItemLabelProvider(this::getLabel)
                .treeItemIconURLsProvider(this::getImageURL)
                .treeItemDecoratorsProvider(variableManager -> this.getDecorators(editingContext, variableManager));
    }

    private StyledString getLabel(VariableManager variableManager) {
        Object self = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        return this.labelService.getStyledLabel(self);
    }

    private List<String> getImageURL(VariableManager variableManager) {
        Object self = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        return this.labelService.getImagePaths(self);
    }

    private List<TreeItemDecorator> getDecorators(IEditingContext editingContext, VariableManager variableManager) {
        var optionalSelf = variableManager.get(RepresentationVariables.SELF.name(), Object.class);
        if (optionalSelf.isEmpty()) {
            return List.of();
        }
        return this.explorerDecoratorService.getDecorators(editingContext, optionalSelf.get(), variableManager);
    }

}
