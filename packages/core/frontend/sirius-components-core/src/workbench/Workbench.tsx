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
import { useTranslation } from 'react-i18next';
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
    outline: 'none',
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

export const Workbench = forwardRef<WorkbenchHandle | null, WorkbenchProps>(
  (
    {
      editingContextId,
      initialRepresentationSelected,
      onRepresentationSelected,
      readOnly,
      initialWorkbenchConfiguration,
    }: WorkbenchProps,
    refWorkbenchHandle: ForwardedRef<WorkbenchHandle | null>
  ) => {
    const { classes } = useWorkbenchStyles();
    const { t } = useTranslation('sirius-components-core', { keyPrefix: 'workbench' });
    const emptyMainAreaRef = useRef<HTMLDivElement | null>(null);
    const restoreEmptyMainAreaFocus = useRef<boolean>(false);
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

    const onClose = (representationsToHide: RepresentationMetadata[]): void => {
      const closedIds = new Set(representationsToHide.map((representation) => representation.id));
      setState((prevState) => {
        const representationsMetadata = prevState.representationsMetadata.filter(
          (representation) => !closedIds.has(representation.id)
        );
        const displayedRepresentation = prevState.displayedRepresentationMetadata;
        let displayedRepresentationMetadata = displayedRepresentation;
        if (displayedRepresentation && closedIds.has(displayedRepresentation.id)) {
          const previousIndex = prevState.representationsMetadata.findIndex(
            (representation) => representation.id === displayedRepresentation.id
          );
          displayedRepresentationMetadata =
            prevState.representationsMetadata
              .slice(previousIndex + 1)
              .find((representation) => !closedIds.has(representation.id)) ??
            representationsMetadata[representationsMetadata.length - 1] ??
            null;
        }
        return { ...prevState, representationsMetadata, displayedRepresentationMetadata };
      });
    };

    // Closing every tab unmounts the focused tab, so the focus is moved to the empty main area once the new state is
    // rendered. The decision is taken from the rendered tabs, which are the ones the user acted upon.
    const onNavigationClose = (representationsToHide: RepresentationMetadata[]): void => {
      const closedIds = new Set(representationsToHide.map((representation) => representation.id));
      restoreEmptyMainAreaFocus.current = state.representationsMetadata.every((representation) =>
        closedIds.has(representation.id)
      );
      onClose(representationsToHide);
    };

    useEffect(() => {
      if (restoreEmptyMainAreaFocus.current) {
        emptyMainAreaRef.current?.focus();
        restoreEmptyMainAreaFocus.current = false;
      }
    }, [state.representationsMetadata]);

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
    let main = (
      <div
        className={classes.main}
        ref={emptyMainAreaRef}
        tabIndex={-1}
        role="region"
        aria-label={t('mainArea')}
        data-testid="workbench-main-area">
        <MainComponent editingContextId={editingContextId} readOnly={readOnly} />
      </div>
    );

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
        onRepresentationUnavailable: () => onClose([displayedRepresentationMetadata]),
      };
      if (RepresentationComponent) {
        main = (
          <div className={classes.representationArea} data-testid="representation-area">
            <RepresentationNavigation
              representations={state.representationsMetadata}
              displayedRepresentation={displayedRepresentationMetadata}
              onRepresentationClick={onRepresentationClick}
              ref={refRepresentationNavigationHandle}
              onClose={onNavigationClose}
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
