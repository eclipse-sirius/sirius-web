/*******************************************************************************
 * Copyright (c) 2021, 2026 Obeo.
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
import { ForwardedRef, forwardRef, RefObject, useEffect, useImperativeHandle, useRef, useState } from 'react';
import { makeStyles } from 'tss-react/mui';
import { useComponent } from '../extension/useComponent';
import { useData } from '../extension/useData';
import { GQLRepresentationMetadata } from '../representationmetadata/useRepresentationMetadata.types';
import { Selection } from '../selection/SelectionContext.types';
import { useSelection } from '../selection/useSelection';
import { Panels } from './Panels';
import { RepresentationNavigation } from './RepresentationNavigation';
import { useEditingContextEventSubscription } from './useEditingContextEventSubscription';
import {
  GQLEditingContextEventPayload,
  GQLProjectSemanticDataDeletionEventPayload,
  GQLRepresentationRenamedEventPayload,
} from './useEditingContextEventSubscription.types';
import { useSynchronizeRepresentationWithSelection } from './useSynchronizeRepresentationWithSelection';
import { useSynchronizeRepresentationWithWorkbenchConfiguration } from './useSynchronizeRepresentationWithWorkbenchConfiguration';
import {
  RepresentationComponentProps,
  RepresentationMetadata,
  RepresentationNavigationHandle,
  WorkbenchHandle,
  WorkbenchMainRepresentationHandle,
  WorkbenchPanelsHandle,
  WorkbenchProps,
  WorkbenchSidePanelConfiguration,
  WorkbenchState,
  WorkbenchViewContribution,
} from './Workbench.types';
import { WorkbenchContext } from './WorkbenchContext';
import { WorkbenchContextValue } from './WorkbenchContext.types';
import {
  representationFactoryExtensionPoint,
  workbenchMainAreaExtensionPoint,
  workbenchViewContributionExtensionPoint,
} from './WorkbenchExtensionPoints';

const useWorkbenchStyles = makeStyles()(() => ({
  main: {
    display: 'grid',
    gridTemplateRows: 'minmax(0, 1fr)',
    gridTemplateColumns: '1fr',
  },
  representationArea: {
    display: 'grid',
    gridTemplateColumns: '1fr',
    gridTemplateRows: 'min-content minmax(0, 1fr)',
    overflow: 'auto',
  },
}));

const isRepresentationRenamedEventPayload = (
  payload: GQLEditingContextEventPayload | null
): payload is GQLRepresentationRenamedEventPayload =>
  !!payload && payload.__typename === 'RepresentationRenamedEventPayload';

const isProjectSemanticDataDeletionEventPayload = (
  payload: GQLEditingContextEventPayload | null
): payload is GQLProjectSemanticDataDeletionEventPayload =>
  !!payload && payload.__typename === 'ProjectSemanticDataDeletionEventPayload';

export const Workbench = forwardRef<WorkbenchHandle | null, WorkbenchProps>(
  (
    {
      editingContextId,
      initialRepresentationSelected,
      onRepresentationSelected,
      onEditingContextDeleted,
      readOnly,
      initialWorkbenchConfiguration,
    }: WorkbenchProps,
    refWorkbenchHandle: ForwardedRef<WorkbenchHandle | null>
  ) => {
    const { classes } = useWorkbenchStyles();
    const [state, setState] = useState<WorkbenchState>({
      id: crypto.randomUUID(),
      displayedRepresentationMetadata: initialRepresentationSelected,
      representationsMetadata: initialRepresentationSelected ? [initialRepresentationSelected] : [],
    });

    const { data: synchronizeWithSelectionData } = useSynchronizeRepresentationWithSelection(editingContextId);
    useEffect(() => {
      const selectedRepresentationMetadata: GQLRepresentationMetadata[] =
        synchronizeWithSelectionData?.viewer.editingContext.representations.edges.map((edge) => edge.node) ?? [];
      if (
        selectedRepresentationMetadata.length > 0 &&
        selectedRepresentationMetadata[0]?.id !== state.displayedRepresentationMetadata?.id
      ) {
        const displayedRepresentationMetadata: RepresentationMetadata | null =
          selectedRepresentationMetadata[0] ?? null;

        const representationsMetadata = [...state.representationsMetadata];
        const newRepresentationsMetadata = selectedRepresentationMetadata.filter(
          (selectedRepresentation) =>
            !representationsMetadata.find((representation) => selectedRepresentation.id === representation.id)
        );

        const newSelectedRepresentations = [...representationsMetadata, ...newRepresentationsMetadata];

        setState((prevState) => ({
          ...prevState,
          displayedRepresentationMetadata: displayedRepresentationMetadata,
          representationsMetadata: newSelectedRepresentations,
        }));
      }
    }, [synchronizeWithSelectionData]);

    const { representationMetadata: workbenchConfigurationRepresentationMetadata } =
      useSynchronizeRepresentationWithWorkbenchConfiguration(editingContextId, initialWorkbenchConfiguration);

    useEffect(() => {
      if (workbenchConfigurationRepresentationMetadata) {
        const representationsMetadata = [...state.representationsMetadata];
        const newRepresentationsMetadata = workbenchConfigurationRepresentationMetadata.filter(
          (selectedRepresentation) =>
            !representationsMetadata.find((representation) => selectedRepresentation.id === representation.id)
        );

        const newSelectedRepresentations = [...representationsMetadata, ...newRepresentationsMetadata];

        const activeRepresentationId: string | null =
          (initialWorkbenchConfiguration?.mainPanel?.representationEditors ?? []).find((editor) => editor.isActive)
            ?.representationId ?? null;
        let displayedRepresentationMetadata: GQLRepresentationMetadata | null = null;
        if (activeRepresentationId) {
          displayedRepresentationMetadata =
            workbenchConfigurationRepresentationMetadata.find((metadata) => metadata.id === activeRepresentationId) ??
            null;
        }

        setState((prevState) => ({
          ...prevState,
          displayedRepresentationMetadata,
          representationsMetadata: newSelectedRepresentations,
        }));
      }
    }, [(workbenchConfigurationRepresentationMetadata ?? []).map((metadata) => metadata.id).join(', ')]);

    const refRepresentationNavigationHandle: RefObject<RepresentationNavigationHandle | null> =
      useRef<RepresentationNavigationHandle | null>(null);
    const refDisplayedRepresentationHandle: RefObject<WorkbenchMainRepresentationHandle | null> =
      useRef<WorkbenchMainRepresentationHandle | null>(null);
    const refPanelsHandle: RefObject<WorkbenchPanelsHandle | null> = useRef<WorkbenchPanelsHandle | null>(null);
    useImperativeHandle(refWorkbenchHandle, () => {
      return {
        getConfiguration: () => {
          return {
            mainPanel: refRepresentationNavigationHandle.current?.getMainPanelConfiguration() ?? null,
            workbenchPanels: refPanelsHandle.current?.getWorkbenchPanelConfigurations() ?? [],
          };
        },
        applySelection: (selection: Selection) => {
          refPanelsHandle.current?.getWorkbenchPanelHandles().forEach((handle) => {
            handle.getWorkbenchViewHandles().map((viewHandle) => {
              if (viewHandle.applySelection) {
                viewHandle.applySelection(selection);
              }
            });
          });
          if (refDisplayedRepresentationHandle.current && refDisplayedRepresentationHandle.current.applySelection) {
            refDisplayedRepresentationHandle.current.applySelection(selection);
          }
        },
      };
    });

    const { payload: editingContextEventPayload } = useEditingContextEventSubscription(editingContextId);
    useEffect(() => {
      if (isRepresentationRenamedEventPayload(editingContextEventPayload)) {
        const { representationId, newLabel } = editingContextEventPayload;
        const representationsMetadata = [...state.representationsMetadata];

        representationsMetadata.forEach((representationMetadata) => {
          if (representationMetadata.id === representationId) {
            representationMetadata.label = newLabel;
          }
        });

        setState((prevState) => ({
          ...prevState,
          representationsMetadata: representationsMetadata,
        }));
      }
    }, [editingContextEventPayload]);

    useEffect(() => {
      if (isProjectSemanticDataDeletionEventPayload(editingContextEventPayload) && onEditingContextDeleted) {
        onEditingContextDeleted();
      }
    }, [editingContextEventPayload, onEditingContextDeleted]);

    const onClose = (representationToHide: RepresentationMetadata) => {
      const previousIndex = state.representationsMetadata.findIndex(
        (representation) =>
          state.displayedRepresentationMetadata && representation.id === state.displayedRepresentationMetadata.id
      );
      const newRepresentationsMetadata = state.representationsMetadata.filter(
        (representation) => representation.id !== representationToHide.id
      );

      if (newRepresentationsMetadata.length === 0) {
        // There are no representations anymore
        setState((prevState) => ({
          ...prevState,
          displayedRepresentationMetadata: null,
          representationsMetadata: [],
        }));
      } else {
        const newIndex = newRepresentationsMetadata.findIndex(
          (representation) =>
            state.displayedRepresentationMetadata && representation.id === state.displayedRepresentationMetadata.id
        );

        if (newIndex !== -1) {
          // The previously displayed representation has not been closed
          setState((prevState) => ({
            ...prevState,
            representationsMetadata: newRepresentationsMetadata,
          }));
        } else if (newRepresentationsMetadata.length === previousIndex) {
          // The previous representation has been closed and it was the last one
          const displayedRepresentationMetadata = newRepresentationsMetadata[previousIndex - 1];
          setState((prevState) => ({
            ...prevState,
            displayedRepresentationMetadata: displayedRepresentationMetadata ? displayedRepresentationMetadata : null,
            representationsMetadata: newRepresentationsMetadata,
          }));
        } else {
          const displayedRepresentationMetadata = newRepresentationsMetadata[previousIndex];
          setState((prevState) => ({
            ...prevState,
            displayedRepresentationMetadata: displayedRepresentationMetadata ? displayedRepresentationMetadata : null,
            representationsMetadata: newRepresentationsMetadata,
          }));
        }
      }
    };

    useEffect(() => {
      if (
        state.displayedRepresentationMetadata &&
        state.displayedRepresentationMetadata.id !== initialRepresentationSelected?.id
      ) {
        onRepresentationSelected(state.displayedRepresentationMetadata);
      } else if (state.displayedRepresentationMetadata === null && initialRepresentationSelected) {
        onRepresentationSelected(null);
      }
    }, [onRepresentationSelected, initialRepresentationSelected, state.displayedRepresentationMetadata]);

    const leftPanelConfiguration: WorkbenchSidePanelConfiguration | null =
      (initialWorkbenchConfiguration?.workbenchPanels ?? []).find(
        (configuration) => configuration && configuration.id === 'left'
      ) ?? null;
    const rightPanelConfiguration: WorkbenchSidePanelConfiguration | null =
      (initialWorkbenchConfiguration?.workbenchPanels ?? []).find(
        (configuration) => configuration && configuration.id === 'right'
      ) ?? null;

    const workbenchViewLeftSideContributions: WorkbenchViewContribution[] = [];
    const workbenchViewRightSideContributions: WorkbenchViewContribution[] = [];

    const { data: workbenchViewContributions } = useData(workbenchViewContributionExtensionPoint);
    for (const workbenchViewContribution of workbenchViewContributions) {
      if (leftPanelConfiguration?.views.map((view) => view.id).includes(workbenchViewContribution.id)) {
        workbenchViewLeftSideContributions.push(workbenchViewContribution);
      }
      if (rightPanelConfiguration?.views.map((view) => view.id).includes(workbenchViewContribution.id)) {
        workbenchViewRightSideContributions.push(workbenchViewContribution);
      }
    }
    // Sort the panels according to the backend-supplied order
    workbenchViewLeftSideContributions.sort((contrib1, contrib2) => {
      const position1: number = leftPanelConfiguration?.views?.findIndex((view) => view.id === contrib1.id) || 0;
      const position2: number = leftPanelConfiguration?.views?.findIndex((view) => view.id === contrib2.id) || 0;
      return position1 - position2;
    });
    workbenchViewRightSideContributions.sort((contrib1, contrib2) => {
      const position1: number = rightPanelConfiguration?.views?.findIndex((view) => view.id === contrib1.id) || 0;
      const position2: number = rightPanelConfiguration?.views?.findIndex((view) => view.id === contrib2.id) || 0;
      return position1 - position2;
    });

    const { Component: MainComponent } = useComponent(workbenchMainAreaExtensionPoint);
    let main = <MainComponent editingContextId={editingContextId} readOnly={readOnly} />;

    const { setSelection } = useSelection();
    const onRepresentationClick = (representation: RepresentationMetadata) => {
      setSelection({ entries: [{ id: representation.id }] });
    };

    const { data: representationFactories } = useData(representationFactoryExtensionPoint);
    if (state.displayedRepresentationMetadata) {
      const displayedRepresentationMetadata = state.displayedRepresentationMetadata;
      const RepresentationComponent = representationFactories
        .map((representationFactory) => representationFactory(displayedRepresentationMetadata))
        .find((component) => component != null);
      const props: RepresentationComponentProps = {
        editingContextId,
        readOnly,
        representationId: displayedRepresentationMetadata.id,
        onRepresentationUnavailable: () => onClose(displayedRepresentationMetadata),
      };
      if (RepresentationComponent) {
        main = (
          <div className={classes.representationArea} data-testid="representation-area">
            <RepresentationNavigation
              representations={state.representationsMetadata}
              displayedRepresentation={displayedRepresentationMetadata}
              onRepresentationClick={onRepresentationClick}
              ref={refRepresentationNavigationHandle}
              onClose={onClose}
            />
            <RepresentationComponent
              key={`${editingContextId}#${displayedRepresentationMetadata.id}`}
              {...props}
              ref={refDisplayedRepresentationHandle}
            />
          </div>
        );
      }
    }

    const workbenchContextValue: WorkbenchContextValue = {
      displayedRepresentationMetadata: state.displayedRepresentationMetadata,
      getDisplayedRepresentationHandle: () => {
        return refDisplayedRepresentationHandle.current;
      },
      getWorkbenchPanelHandles: () => {
        return refPanelsHandle.current?.getWorkbenchPanelHandles() ?? [];
      },
    };
    return (
      <WorkbenchContext.Provider value={workbenchContextValue}>
        <Panels
          editingContextId={editingContextId}
          readOnly={readOnly}
          leftContributions={workbenchViewLeftSideContributions}
          leftPanelConfiguration={leftPanelConfiguration}
          leftPanelInitialSize={25}
          rightContributions={workbenchViewRightSideContributions}
          rightPanelConfiguration={rightPanelConfiguration}
          rightPanelInitialSize={25}
          mainArea={main}
          ref={refPanelsHandle}
        />
      </WorkbenchContext.Provider>
    );
  }
);
