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

import { WorkbenchViewConfiguration } from '@eclipse-sirius/sirius-components-core';
import { GQLTree } from '@eclipse-sirius/sirius-components-trees';

export interface ViewsExplorerViewConfiguration extends WorkbenchViewConfiguration {
  defaultExpandedDepth: number;
}

export interface ViewsExplorerViewState {
  expanded: string[];
  expandedByDefault: string[];
  tree: GQLTree | null;
  selectedTreeItemIds: string[];
  filterBar: boolean;
  filterBarText: string;
  filterBarTreeFiltering: boolean;
  maxDepth: number;
}
