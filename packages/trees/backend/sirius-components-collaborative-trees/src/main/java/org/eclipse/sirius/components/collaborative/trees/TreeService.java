/*******************************************************************************
 * Copyright (c) 2019, 2026 Obeo.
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
package org.eclipse.sirius.components.collaborative.trees;

import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.collaborative.trees.api.ITreeLabelFilter;
import org.eclipse.sirius.components.collaborative.trees.api.ITreeService;
import org.eclipse.sirius.components.collaborative.trees.api.TreeCreationParameters;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.representations.GetOrCreateRandomIdProvider;
import org.eclipse.sirius.components.representations.IRepresentationRenderVariableCustomizer;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.trees.Tree;
import org.eclipse.sirius.components.trees.renderer.TreeRenderer;
import org.springframework.stereotype.Service;

/**
 * Services related to the trees.
 *
 * @author sbegaudeau
 */
@Service
public class TreeService implements ITreeService {

    private final List<IRepresentationRenderVariableCustomizer> renderVariableCustomizers;

    private final ITreeLabelFilter treeLabelFilter;

    public TreeService(List<IRepresentationRenderVariableCustomizer> renderVariableCustomizers, ITreeLabelFilter treeLabelFilter) {
        this.renderVariableCustomizers = Objects.requireNonNull(renderVariableCustomizers);
        this.treeLabelFilter = Objects.requireNonNull(treeLabelFilter);
    }

    @Override
    public Tree create(TreeCreationParameters treeCreationParameters) {
        VariableManager variableManager = this.createDefaultVariables(treeCreationParameters);
        for (var renderVariableCustomizer : this.renderVariableCustomizers) {
            variableManager = renderVariableCustomizer.customize(treeCreationParameters.getTreeDescription(), variableManager);
        }

        TreeRenderer treeRenderer = new TreeRenderer(variableManager, treeCreationParameters.getTreeDescription());
        Tree tree = treeRenderer.render();
        return this.treeLabelFilter.filter(tree, treeCreationParameters.getSearchedValue(), treeCreationParameters.getCollapsedIds());
    }

    private VariableManager createDefaultVariables(TreeCreationParameters treeCreationParameters) {
        VariableManager variableManager = new VariableManager();
        variableManager.put(RepresentationVariables.SELF.name(), treeCreationParameters.getTargetObject());
        variableManager.put(CoreVariables.EDITING_CONTEXT.name(), treeCreationParameters.getEditingContext());
        variableManager.put(GetOrCreateRandomIdProvider.PREVIOUS_REPRESENTATION_ID, treeCreationParameters.getId());
        variableManager.put(TreeRenderer.EXPANDED, treeCreationParameters.getExpanded());
        variableManager.put(TreeRenderer.ACTIVE_FILTER_IDS, treeCreationParameters.getActiveFilterIds());
        variableManager.put(TreeRenderer.SEARCHED_VALUE, treeCreationParameters.getSearchedValue());
        return variableManager;
    }

}
