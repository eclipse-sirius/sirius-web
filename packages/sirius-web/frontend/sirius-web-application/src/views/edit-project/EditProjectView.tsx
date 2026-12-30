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
  RepresentationMetadata,
  RepresentationPathContext,
  Selection,
  SelectionContextProvider,
  SelectionEntry,
  Workbench,
  WorkbenchHandle,
} from '@eclipse-sirius/sirius-components-core';
import { ImpactAnalysisDialogContextProvider } from '@eclipse-sirius/sirius-components-impactanalysis';
import {
  TreeToolBarContext,
  TreeToolBarContextValue,
  TreeToolBarContribution,
} from '@eclipse-sirius/sirius-components-trees';
import { RefObject, useEffect, useRef, useState } from 'react';
import { generatePath, Navigate, useLocation, useParams, useSearchParams } from 'react-router-dom';
import { makeStyles } from 'tss-react/mui';
import { ConfirmationDialogSettingsContextProvider } from '../../confirmationDialogSettings/ConfirmationDialogSettingsContext';
import { EditProjectViewParams, EditProjectViewState, TreeToolBarProviderProps } from './EditProjectView.types';
import { EditProjectNavbar } from './navbar/EditProjectNavbar';
import { ProjectContext } from './ProjectContext';
import { SelectionSynchronizer } from './SelectionSynchronizer';
import { NewDocumentModalContribution } from './TreeToolBarContributions/NewDocumentModalContribution';
import { UploadDocumentModalContribution } from './TreeToolBarContributions/UploadDocumentModalContribution';
import { UndoRedo } from './UndoRedo';
import { useInitialWorkbenchConfiguration } from './useInitialWorkbenchConfiguration';
import { useProjectAndRepresentationMetadata } from './useProjectAndRepresentationMetadata';
import { useProjectSubscription } from './useProjectSubscription';
import { useSynchronizeSelectionAndURL } from './useSynchronizeSelectionAndURL';
import { WorkbenchOmnibox } from './WorkbenchOmnibox';

const PROJECT_ID_SEPARATOR = '@';

const useEditProjectViewStyles = makeStyles()((_) => ({
  editProjectView: {
    display: 'grid',
    gridTemplateRows: 'min-content minmax(0, 1fr)',
    gridTemplateColumns: '1fr',
    height: '100vh',
    width: '100vw',
  },
}));

export const EditProjectView = () => {
  const { projectId } = useParams<EditProjectViewParams>();
  return <EditProjectViewContent key={projectId} />;
};

const EditProjectViewContent = () => {
  const { projectId: rawProjectId, representationId } = useParams<EditProjectViewParams>();
  const { classes } = useEditProjectViewStyles();
  const { search } = useLocation();
  const [urlSearchParams] = useSearchParams();

  const separatorIndex = rawProjectId.indexOf(PROJECT_ID_SEPARATOR);
  const projectId: string = separatorIndex !== -1 ? rawProjectId.substring(0, separatorIndex) : rawProjectId;
  const name: string | null =
    separatorIndex !== -1 ? rawProjectId.substring(separatorIndex + 1, rawProjectId.length) : null;

  const [state, setState] = useState<EditProjectViewState>({
    project: null,
    representation: null,
  });

  const { workbenchConfiguration } = useInitialWorkbenchConfiguration(
    state.project ? state.project.currentEditingContext.id : null
  );

  const { data, loading } = useProjectAndRepresentationMetadata(projectId, name, representationId);
  useEffect(() => {
    if (data) {
      const { project } = data.viewer;

      let representation: RepresentationMetadata | null = null;
      if (project?.currentEditingContext.representation) {
        representation = {
          id: project.currentEditingContext.representation.id,
          label: project.currentEditingContext.representation.label,
          kind: project.currentEditingContext.representation.kind,
          iconURLs: project.currentEditingContext.representation.iconURLs,
          description: project.currentEditingContext.representation.description,
        };
      }
      setState((prevState) => ({
        ...prevState,
        project: project,
        representation: representation,
      }));
    }
  }, [data]);

  const { payload } = useProjectSubscription(projectId);
  useEffect(() => {
    if (payload?.__typename === 'ProjectRenamedEventPayload') {
      setState((prevState) => {
        if (prevState.project?.id !== payload.projectId) {
          return prevState;
        }
        return { ...prevState, project: { ...prevState.project, name: payload.newName } };
      });
    }
  }, [payload, state.project?.id]);

  const onRepresentationSelected = (representationMetadata: RepresentationMetadata) => {
    setState((prevState) => ({
      ...prevState,
      representation: representationMetadata,
    }));
  };

  const refWorkbenchHandle: RefObject<WorkbenchHandle | null> = useRef<WorkbenchHandle | null>(null);

  useSynchronizeSelectionAndURL(
    projectId,
    name,
    representationId,
    state.project ? state.project.id : null,
    state.representation ? state.representation.id : null,
    !state.project
  );

  const getRepresentationPath = (representationId: string) => {
    // Note that this should match the corresponding route configuration
    return `/projects/${rawProjectId}/edit/${representationId}`;
  };

  if (
    payload?.__typename === 'ProjectSemanticDataDeletionEventPayload' &&
    payload.editingContextId === state.project?.currentEditingContext?.id
  ) {
    return <Navigate to={`/projects/${projectId}/edit`} replace />;
  }

  if (
    payload?.__typename === 'ProjectSemanticDataRenamedEventPayload' &&
    payload.editingContextId === state.project?.currentEditingContext?.id &&
    payload.newName !== name
  ) {
    const pathname = generatePath('/projects/:projectId/edit/:representationId?', {
      projectId: projectId + PROJECT_ID_SEPARATOR + payload.newName,
      representationId,
    });
    return <Navigate to={{ pathname, search }} replace />;
  }

  const isMissing = !loading && (!data || !data.viewer.project || !data.viewer.project.currentEditingContext);
  if (isMissing) {
    return <Navigate to="/errors/404" replace />;
  }

  let content: React.ReactNode = null;
  if (workbenchConfiguration && state.project && state.project.currentEditingContext) {
    const urlSelectionValue: string = urlSearchParams.get('selection') ?? '';
    const entries: SelectionEntry[] =
      urlSelectionValue.trim().length > 0 ? urlSelectionValue.split(',').map((id) => ({ id })) : [];
    const initialSelection: Selection = { entries };
    content = (
      <ProjectContext.Provider value={{ project: state.project, name }}>
        <ConfirmationDialogSettingsContextProvider projectId={projectId}>
          <SelectionContextProvider initialSelection={initialSelection}>
            <SelectionSynchronizer>
              <RepresentationPathContext.Provider value={{ getRepresentationPath }}>
                <WorkbenchOmnibox
                  editingContextId={state.project.currentEditingContext.id}
                  workbenchHandle={refWorkbenchHandle.current}>
                  <UndoRedo>
                    <EditProjectNavbar workbenchHandle={refWorkbenchHandle.current} />
                    <TreeToolBarProvider>
                      <ImpactAnalysisDialogContextProvider>
                        <Workbench
                          editingContextId={state.project.currentEditingContext.id}
                          initialRepresentationSelected={state.representation}
                          onRepresentationSelected={onRepresentationSelected}
                          readOnly={!state.project.capabilities.canEdit}
                          initialWorkbenchConfiguration={workbenchConfiguration}
                          ref={refWorkbenchHandle}
                        />
                      </ImpactAnalysisDialogContextProvider>
                    </TreeToolBarProvider>
                  </UndoRedo>
                </WorkbenchOmnibox>
              </RepresentationPathContext.Provider>
            </SelectionSynchronizer>
          </SelectionContextProvider>
        </ConfirmationDialogSettingsContextProvider>
      </ProjectContext.Provider>
    );
  }

  return <div className={classes.editProjectView}>{content}</div>;
};

const TreeToolBarProvider = ({ children }: TreeToolBarProviderProps) => {
  const treeToolBarContributions: TreeToolBarContextValue = [
    <TreeToolBarContribution component={NewDocumentModalContribution} />,
    <TreeToolBarContribution component={UploadDocumentModalContribution} />,
  ];

  return <TreeToolBarContext.Provider value={treeToolBarContributions}>{children}</TreeToolBarContext.Provider>;
};
