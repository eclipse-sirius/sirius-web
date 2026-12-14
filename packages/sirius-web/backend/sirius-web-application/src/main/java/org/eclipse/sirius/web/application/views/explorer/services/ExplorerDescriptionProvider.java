/*******************************************************************************
 * Copyright (c) 2024, 2026 Obeo.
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

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IEditingContextRepresentationDescriptionProvider;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.representations.IRepresentationDescription;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.trees.description.TreeDescription;
import org.eclipse.sirius.components.trees.renderer.TreeRenderer;
import org.eclipse.sirius.web.application.views.explorer.ExplorerEventProcessorFactory;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerChildrenProvider;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerElementsProvider;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerInteractionDescriptionProvider;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerRenderingDescriptionProvider;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerServices;
import org.springframework.stereotype.Service;

/**
 * This class is used to provide the description of the explorer.
 *
 * @author hmarchadour
 */
@Service
public class ExplorerDescriptionProvider implements IEditingContextRepresentationDescriptionProvider {

    public static final String DESCRIPTION_ID = "explorer_tree_description";

    public static final String DOCUMENT_KIND = "siriusWeb://document";

    public static final String PREFIX = "explorer://";

    public static final String REPRESENTATION_NAME = "Explorer";

    public static final String EXISTING_REPRESENTATIONS = "existingRepresentations";

    private final IExplorerElementsProvider explorerElementsProvider;

    private final IExplorerChildrenProvider explorerChildrenProvider;

    private final IExplorerServices explorerServices;

    private final IExplorerRenderingDescriptionProvider explorerRenderingDescriptionProvider;

    private final IExplorerInteractionDescriptionProvider explorerInteractionDescriptionProvider;

    public ExplorerDescriptionProvider(IExplorerElementsProvider explorerElementsProvider, IExplorerChildrenProvider explorerChildrenProvider, IExplorerServices explorerServices,
            IExplorerRenderingDescriptionProvider explorerRenderingDescriptionProvider, IExplorerInteractionDescriptionProvider explorerInteractionDescriptionProvider) {
        this.explorerElementsProvider = Objects.requireNonNull(explorerElementsProvider);
        this.explorerChildrenProvider = Objects.requireNonNull(explorerChildrenProvider);
        this.explorerServices = Objects.requireNonNull(explorerServices);
        this.explorerRenderingDescriptionProvider = Objects.requireNonNull(explorerRenderingDescriptionProvider);
        this.explorerInteractionDescriptionProvider = Objects.requireNonNull(explorerInteractionDescriptionProvider);
    }

    @Override
    public List<IRepresentationDescription> getRepresentationDescriptions(IEditingContext editingContext) {
        var builder = TreeDescription.newTreeDescription(DESCRIPTION_ID)
                .label(REPRESENTATION_NAME)
                .idProvider(this::getTreeId)
                .treeItemIdProvider(this::getTreeItemId)
                .kindProvider(this::getKind)
                .targetObjectIdProvider(variableManager -> variableManager.get(CoreVariables.EDITING_CONTEXT.name(), IEditingContext.class).map(IEditingContext::getId).orElse(null))
                .parentObjectProvider(this::getParentObject)
                .elementsProvider(this.explorerElementsProvider::getElements)
                .hasChildrenProvider(this.explorerChildrenProvider::hasChildren)
                .childrenProvider(this.explorerChildrenProvider::getChildren)
                // This predicate will NOT be used while creating the explorer, but we don't want to see the description of the
                // explorer in the list of representations that can be created. Thus, we will return false all the time.
                .canCreatePredicate(variableManager -> false)
                .treeItemObjectProvider(this::getTreeItemObject)
                .iconURLsProvider(variableManager -> List.of("/explorer/explorer.svg"));
        this.explorerRenderingDescriptionProvider.configure(builder, editingContext);
        this.explorerInteractionDescriptionProvider.configure(builder);
        return List.of(builder.build());
    }

    private String getTreeId(VariableManager variableManager) {
        List<?> expandedObjects = variableManager.get(TreeRenderer.EXPANDED, List.class).orElse(List.of());
        List<?> activatedFilters = variableManager.get(TreeRenderer.ACTIVE_FILTER_IDS, List.class).orElse(List.of());
        return this.getExplorerTreeId(expandedObjects, activatedFilters);
    }

    private String getExplorerTreeId(List<?> expandedObjects, List<?> activatedFilters) {
        List<String> expandedObjectIds = expandedObjects.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(id -> URLEncoder.encode(id, StandardCharsets.UTF_8))
                .toList();

        List<String> activatedFilterIds = activatedFilters.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(id -> URLEncoder.encode(id, StandardCharsets.UTF_8))
                .toList();

        return PREFIX + "?" + ExplorerEventProcessorFactory.TREE_DESCRIPTION_ID_PARAMETER + "=" + URLEncoder.encode(DESCRIPTION_ID, StandardCharsets.UTF_8) + "&expandedIds=[" + String.join(",", expandedObjectIds) + "]&activeFilterIds=[" + String.join(",", activatedFilterIds) + "]";
    }

    private String getTreeItemId(VariableManager variableManager) {
        Object self = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        return this.explorerServices.getTreeItemId(self);
    }

    private String getKind(VariableManager variableManager) {
        Object self = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        return this.explorerServices.getKind(self);
    }

    private Object getTreeItemObject(VariableManager variableManager) {
        var optionalTreeItemId = variableManager.get(TreeDescription.ID, String.class);
        var optionalEditingContext = variableManager.get(CoreVariables.EDITING_CONTEXT.name(), IEditingContext.class);
        return this.explorerServices.getTreeItemObject(optionalTreeItemId.orElse(null), optionalEditingContext.orElse(null));
    }

    private Object getParentObject(VariableManager variableManager) {
        Object self = variableManager.getVariables().get(RepresentationVariables.SELF.name());
        var optionalTreeItemId = variableManager.get(TreeDescription.ID, String.class);
        var optionalEditingContext = variableManager.get(CoreVariables.EDITING_CONTEXT.name(), IEditingContext.class);
        return this.explorerServices.getParent(self, optionalTreeItemId.orElse(null), optionalEditingContext.orElse(null));
    }

}
