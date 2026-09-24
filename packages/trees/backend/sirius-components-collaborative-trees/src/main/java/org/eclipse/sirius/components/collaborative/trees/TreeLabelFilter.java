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
package org.eclipse.sirius.components.collaborative.trees;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.eclipse.sirius.components.collaborative.trees.api.ITreeLabelFilter;
import org.eclipse.sirius.components.trees.Tree;
import org.eclipse.sirius.components.trees.TreeItem;
import org.springframework.stereotype.Service;

/**
 * Filters the rendered content of a tree.
 *
 * @author mcharfadi
 */
@Service
public class TreeLabelFilter implements ITreeLabelFilter {

    @Override
    public Tree filter(Tree tree, String searchedValue, List<String> collapsedIds) {
        if (searchedValue.isEmpty()) {
            return tree;
        }

        String normalizedSearchedValue = searchedValue.toLowerCase(Locale.ROOT);
        Set<String> collapsedIdSet = Set.copyOf(collapsedIds);
        var children = tree.getChildren().stream()
                .map(treeItem -> this.filter(treeItem, normalizedSearchedValue, collapsedIdSet))
                .flatMap(Optional::stream)
                .toList();

        return Tree.newTree(tree.getId())
                .descriptionId(tree.getDescriptionId())
                .targetObjectId(tree.getTargetObjectId())
                .children(children)
                .build();
    }

    private Optional<TreeItem> filter(TreeItem treeItem, String normalizedSearchedValue, Set<String> collapsedIds) {
        boolean matches = treeItem.getLabel().toString().toLowerCase(Locale.ROOT).contains(normalizedSearchedValue);
        var children = treeItem.getChildren().stream()
                .map(child -> this.filter(child, normalizedSearchedValue, collapsedIds))
                .flatMap(Optional::stream)
                .toList();

        if (matches || !children.isEmpty()) {
            var visibleChildren = children;
            if (collapsedIds.contains(treeItem.getId())) {
                visibleChildren = List.of();
            }
            return Optional.of(TreeItem.newTreeItem(treeItem.getId())
                    .kind(treeItem.getKind())
                    .label(treeItem.getLabel())
                    .editable(treeItem.isEditable())
                    .deletable(treeItem.isDeletable())
                    .selectable(treeItem.isSelectable())
                    .iconURL(treeItem.getIconURL())
                    .decorators(treeItem.getDecorators())
                    .children(visibleChildren)
                    .hasChildren(!children.isEmpty())
                    .expanded(!visibleChildren.isEmpty())
                    .build());
        }
        return Optional.empty();
    }
}
