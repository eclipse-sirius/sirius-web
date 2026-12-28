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
import {
  ViewAccordion,
  ViewAccordionContent,
  ViewAccordionToolbar,
  WorkbenchViewComponentProps,
  WorkbenchViewHandle,
} from '@eclipse-sirius/sirius-components-core';
import { FilterBarContextProvider } from '@eclipse-sirius/sirius-components-trees';
import { ForwardedRef, forwardRef } from 'react';
import { ExplorerFilterContextProvider } from './ExplorerFilterContext';
import { ExplorerInteractionContextProvider } from './ExplorerInteractionContext';
import { ExplorerSelectionContextProvider } from './ExplorerSelectionContext';
import { ExplorerSubscriptionContainer } from './ExplorerSubscriptionContainer';
import { ExplorerToolbarRenderer } from './ExplorerToolbarRenderer';
import { ExplorerTreeRenderer } from './ExplorerTreeRenderer';
import { ExplorerViewConfiguration } from './ExplorerView.types';
import { useExplorerDescriptions } from './useExplorerDescriptions';

export const ExplorerView = forwardRef<WorkbenchViewHandle, WorkbenchViewComponentProps>(
  (
    { editingContextId, id, initialConfiguration, readOnly }: WorkbenchViewComponentProps,
    ref: ForwardedRef<WorkbenchViewHandle>
  ) => {
    const initialExplorerViewConfiguration: ExplorerViewConfiguration =
      initialConfiguration as unknown as ExplorerViewConfiguration;

    const configuredActiveTreeDescriptionId = initialExplorerViewConfiguration?.activeTreeDescriptionId ?? null;
    const configuredTreeFilters = initialExplorerViewConfiguration?.activeTreeFilters ?? [];

    const { explorerDescriptions, loading: descriptionsLoading } = useExplorerDescriptions(editingContextId);

    return (
      <FilterBarContextProvider>
        <ExplorerInteractionContextProvider
          editingContextId={editingContextId}
          descriptionsLoading={descriptionsLoading}
          activeTreeDescriptionId={configuredActiveTreeDescriptionId}
          explorerDescriptions={explorerDescriptions}>
          <ExplorerFilterContextProvider editingContextId={editingContextId} initialTreeFilters={configuredTreeFilters}>
            <ExplorerSubscriptionContainer editingContextId={editingContextId}>
              <ExplorerSelectionContextProvider id={id} editingContextId={editingContextId} refHandle={ref}>
                <ViewAccordion id={id} title="Explorer">
                  <ViewAccordionToolbar>
                    <ExplorerToolbarRenderer
                      editingContextId={editingContextId}
                      readOnly={readOnly}
                      explorerDescriptions={explorerDescriptions}
                    />
                  </ViewAccordionToolbar>
                  <ViewAccordionContent>
                    <ExplorerTreeRenderer editingContextId={editingContextId} readOnly={readOnly} />
                  </ViewAccordionContent>
                </ViewAccordion>
              </ExplorerSelectionContextProvider>
            </ExplorerSubscriptionContainer>
          </ExplorerFilterContextProvider>
        </ExplorerInteractionContextProvider>
      </FilterBarContextProvider>
    );
  }
);
