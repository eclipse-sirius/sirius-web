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

import { TreeDescriptionMetadata } from './TreeDescriptionsMenu.types';
import { UseTreeStateLocalStorageValue } from './useLocalStorageTreeState.types';

export interface ExplorerInteractionContextValue extends UseTreeStateLocalStorageValue {
  collapsed: string[];
}

export interface ExplorerInteractionContextState {
  collapsed: { [key: string]: string[] };
}

export interface ExplorerInteractionContextProviderProps {
  editingContextId: string;
  activeTreeDescriptionId: string | null;
  explorerDescriptions: TreeDescriptionMetadata[];
  descriptionsLoading: boolean;
  children: React.ReactNode;
}
