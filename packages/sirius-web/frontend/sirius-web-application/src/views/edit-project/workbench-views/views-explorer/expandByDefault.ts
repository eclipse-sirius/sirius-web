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
import { GQLTreeItem } from '@eclipse-sirius/sirius-components-trees';
import { DefaultExpansionState } from './expandByDefault.types';

const collectExpandableItemIds = (treeItems: GQLTreeItem[], depth: number): string[] => {
  if (depth <= 0) {
    return [];
  }
  return treeItems
    .filter((treeItem) => treeItem.hasChildren)
    .flatMap((treeItem) => [treeItem.id, ...collectExpandableItemIds(treeItem.children ?? [], depth - 1)]);
};

/**
 * Expands the tree items of the first levels of the tree which have not already been expanded by default.
 * Each item is only expanded once in order to preserve the items which have been collapsed by the end user.
 */
export const expandByDefault = (
  treeItems: GQLTreeItem[],
  defaultExpandedDepth: number,
  previousState: DefaultExpansionState
): DefaultExpansionState => {
  const newItemIds = collectExpandableItemIds(treeItems, defaultExpandedDepth).filter(
    (id) => !previousState.expandedByDefault.includes(id)
  );
  if (newItemIds.length === 0) {
    return previousState;
  }
  return {
    expanded: [...previousState.expanded, ...newItemIds.filter((id) => !previousState.expanded.includes(id))],
    expandedByDefault: [...previousState.expandedByDefault, ...newItemIds],
  };
};
