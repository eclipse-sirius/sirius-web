/*******************************************************************************
 * Copyright (c) 2025, 2026 Obeo.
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
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createRef } from 'react';
import { afterEach, expect, test, vi } from 'vitest';
import { Workbench } from '../Workbench';
import {
  RepresentationMetadata,
  WorkbenchConfiguration,
  WorkbenchHandle,
  WorkbenchViewConfiguration,
} from '../Workbench.types';
import { WorkbenchTestEnvironment } from './WorkbenchTestEnvironment';

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

const defaultWorkbenchConfiguration: WorkbenchConfiguration = {
  mainPanel: null,
  workbenchPanels: [
    {
      id: 'left',
      isOpen: true,
      views: [
        { id: 'explorer-view', isActive: true },
        { id: 'validation-view', isActive: false },
        { id: 'search-view', isActive: false },
      ],
    },
    {
      id: 'right',
      isOpen: true,
      views: [
        { id: 'details-view', isActive: true },
        { id: 'query-view', isActive: false },
        { id: 'representations-view', isActive: false },
        { id: 'related-elements-view', isActive: false },
      ],
    },
  ],
};

test('given a workbench, when no representation is opened, then the main area should be rendered', () => {
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  expect(screen.getByTestId('main-area')).not.toBeNull();
});

test('given a workbench, when views are provided, then they should be rendered', () => {
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  expect(screen.getByTestId('explorer-view')).not.toBeNull();
  expect(screen.getByTestId('details-view')).not.toBeNull();
});

test('given a workbench, when a representation is opened initially, then it should be rendered', () => {
  const representationMetadata: RepresentationMetadata = {
    id: 'representation-id',
    label: 'Representation',
    kind: 'kind',
    iconURLs: [],
    description: {
      id: 'representation-description-id',
    },
  };

  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={representationMetadata}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  expect(screen.queryByTestId('main-area')).toBeNull();
  expect(screen.getByTestId('representation-id')).not.toBeNull();
});

test('given a workbench, when we open a representation, then it should be rendered', async () => {
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  expect(screen.getByTestId('main-area')).not.toBeNull();

  await userEvent.click(screen.getByTestId('explorer-first-representation'));
  const firstRepresentation = await screen.findByTestId('first-representation');
  expect(firstRepresentation).not.toBeNull();
  expect(screen.queryByTestId('main-area')).toBeNull();
});

test('given a workbench with an opened representation, when it becomes unavailable, then it should be closed', async () => {
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  await userEvent.click(screen.getByTestId('explorer-first-representation'));
  await screen.findByTestId('first-representation');

  await userEvent.click(screen.getByTestId('first-representation-unavailable'));

  expect(screen.getByTestId('main-area')).not.toBeNull();
  expect(screen.queryByTestId('first-representation')).toBeNull();
});

test('given a workbench, when ask for data across workbench views, then we can retrieve it', async () => {
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
      />
    </WorkbenchTestEnvironment>
  );

  expect(screen.getByTestId('explorer-view')).not.toBeNull();
  expect(screen.getByTestId('details-view')).not.toBeNull();

  await userEvent.click(screen.getByTestId('details-view-refresh'));
  expect(screen.getByTestId('details-view-content').textContent).toContain('Value from the explorer');
});

const getExplorerViewConfiguration = (workbenchHandle: WorkbenchHandle | null): WorkbenchViewConfiguration | null =>
  workbenchHandle
    ?.getConfiguration()
    .workbenchPanels.find((panel) => panel.id === 'left')
    ?.views.find((view) => view.id === 'explorer-view') ?? null;

const renderWorkbenchWithExplorerConfiguration = (isOpen: boolean, isActive: boolean) => {
  const explorerViewConfiguration = {
    __typename: 'ExplorerViewConfiguration',
    id: 'explorer-view',
    isActive,
    key: 'Initial value',
  };
  const workbenchConfiguration: WorkbenchConfiguration = {
    mainPanel: null,
    workbenchPanels: [{ id: 'left', isOpen, views: [explorerViewConfiguration] }],
  };
  const workbenchHandle = createRef<WorkbenchHandle>();
  render(
    <WorkbenchTestEnvironment initialSelection={null}>
      <Workbench
        editingContextId="editing-context-id"
        initialRepresentationSelected={null}
        initialWorkbenchConfiguration={workbenchConfiguration}
        onRepresentationSelected={() => {}}
        readOnly={false}
        ref={workbenchHandle}
      />
    </WorkbenchTestEnvironment>
  );
  return workbenchHandle;
};

test('given a displayed view, when the configuration is requested, then the properties come from the view', () => {
  const workbenchHandle = renderWorkbenchWithExplorerConfiguration(true, true);

  expect(getExplorerViewConfiguration(workbenchHandle.current)).toEqual({
    id: 'explorer-view',
    isActive: true,
    key: 'Value from the explorer',
  });
});

test('given a hidden view, when the configuration is requested, then its initial properties are preserved', () => {
  const workbenchHandle = renderWorkbenchWithExplorerConfiguration(true, false);

  expect(screen.queryByTestId('explorer-view')).toBeNull();
  expect(getExplorerViewConfiguration(workbenchHandle.current)).toEqual({
    id: 'explorer-view',
    isActive: false,
    key: 'Initial value',
  });
});

test('given a closed panel, when the configuration is requested, then the initial properties of its views are preserved', () => {
  const workbenchHandle = renderWorkbenchWithExplorerConfiguration(false, true);

  expect(screen.queryByTestId('explorer-view')).toBeNull();
  expect(getExplorerViewConfiguration(workbenchHandle.current)).toEqual({
    id: 'explorer-view',
    isActive: true,
    key: 'Initial value',
  });
});
