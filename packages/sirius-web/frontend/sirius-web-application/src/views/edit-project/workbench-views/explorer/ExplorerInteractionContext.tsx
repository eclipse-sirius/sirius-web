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

import { FilterBarContext, FilterBarContextValue } from '@eclipse-sirius/sirius-components-trees';
import React, { useContext, useEffect, useState } from 'react';
import {
  ExplorerInteractionContextProviderProps,
  ExplorerInteractionContextState,
  ExplorerInteractionContextValue,
} from './ExplorerInteractionContext.types';
import { useLocalStorageTreeState } from './useLocalStorageTreeState';

const defaultValue: ExplorerInteractionContextValue = {
  activeTreeDescriptionId: null,
  expanded: [],
  collapsed: [],
  maxDepth: 1,
  ready: false,
  setActiveDescriptionId: () => {},
  onExpandedElementChange: () => {},
};

export const ExplorerInteractionContext = React.createContext<ExplorerInteractionContextValue>(defaultValue);

export const ExplorerInteractionContextProvider = ({
  editingContextId,
  activeTreeDescriptionId: configuredActiveTreeDescriptionId,
  explorerDescriptions,
  descriptionsLoading,
  children,
}: ExplorerInteractionContextProviderProps) => {
  const { filterBarText, filterBarTreeFiltering } = useContext<FilterBarContextValue>(FilterBarContext);
  const treeState = useLocalStorageTreeState(
    editingContextId,
    configuredActiveTreeDescriptionId,
    explorerDescriptions,
    descriptionsLoading
  );
  const { activeTreeDescriptionId } = treeState;
  const [state, setState] = useState<ExplorerInteractionContextState>({ collapsed: {} });

  useEffect(() => {
    setState({ collapsed: {} });
  }, [editingContextId, explorerDescriptions]);

  const onExpandedElementChange = (newExpandedIds: string[], newMaxDepth: number): void => {
    if (filterBarText && filterBarTreeFiltering && activeTreeDescriptionId) {
      setState((prevState) => ({
        collapsed: {
          ...prevState.collapsed,
          [activeTreeDescriptionId]: newExpandedIds,
        },
      }));
    } else {
      treeState.onExpandedElementChange(newExpandedIds, newMaxDepth);
    }
  };

  return (
    <ExplorerInteractionContext.Provider
      value={{
        ...treeState,
        collapsed: activeTreeDescriptionId ? state.collapsed[activeTreeDescriptionId] ?? [] : [],
        onExpandedElementChange,
      }}>
      {children}
    </ExplorerInteractionContext.Provider>
  );
};
