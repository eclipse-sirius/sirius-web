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
import { cleanup, createEvent, fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createInstance } from 'i18next';
import { createRef } from 'react';
import { I18nextProvider } from 'react-i18next';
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

const tabMenuResources = {
  representationNavigationTab: {
    close: 'Close',
    closeOthers: 'Close Others',
    closeTabsBefore: 'Close Tabs Before',
    closeTabsAfter: 'Close Tabs After',
    closeAll: 'Close All',
  },
  workbench: {
    mainArea: 'Main area',
  },
};

const renderThreeRepresentations = async (): Promise<void> => {
  const i18n = createInstance();
  await i18n.init({
    lng: 'en',
    resources: { en: { 'sirius-components-core': tabMenuResources } },
  });
  render(
    <I18nextProvider i18n={i18n}>
      <WorkbenchTestEnvironment initialSelection={null}>
        <Workbench
          editingContextId="editing-context-id"
          initialRepresentationSelected={{
            id: 'third-representation',
            label: 'Third representation',
            kind: 'kind',
            iconURLs: [],
            description: { id: 'representation-description-id' },
          }}
          initialWorkbenchConfiguration={defaultWorkbenchConfiguration}
          onRepresentationSelected={() => {}}
          readOnly={false}
        />
      </WorkbenchTestEnvironment>
    </I18nextProvider>
  );
  await userEvent.click(screen.getByTestId('explorer-first-representation'));
  await screen.findByTestId('first-representation');
  await userEvent.click(screen.getByTestId('explorer-second-representation'));
  await screen.findByTestId('second-representation');
};

const getTab = (label: string): HTMLElement => screen.getByTestId(`representation-tab-${label}`);

const getRepresentationTabs = (): HTMLElement[] =>
  screen.queryAllByRole('tab').filter((tab) => tab.hasAttribute('data-representationid'));

const openTabMenuWithMouse = async (tab: HTMLElement): Promise<void> => {
  await userEvent.pointer({ keys: '[MouseRight]', target: tab });
};

const openTabMenuWithKeyboard = async (tab: HTMLElement): Promise<void> => {
  tab.focus();
  await userEvent.keyboard('{Shift>}{F10}{/Shift}');
};

test('given a tab, when opening its menu, then all the closing actions are available', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithMouse(getTab('Representation first-representation'));
  expect(screen.getAllByRole('menuitem').map((item) => item.textContent)).toEqual([
    'Close',
    'Close Others',
    'Close Tabs Before',
    'Close Tabs After',
    'Close All',
  ]);
});

test.each([
  { action: 'Close', remaining: ['third-representation', 'second-representation'], active: 'second-representation' },
  { action: 'Close Others', remaining: ['first-representation'], active: 'first-representation' },
  {
    action: 'Close Tabs Before',
    remaining: ['first-representation', 'second-representation'],
    active: 'second-representation',
  },
  {
    action: 'Close Tabs After',
    remaining: ['third-representation', 'first-representation'],
    active: 'first-representation',
  },
  { action: 'Close All', remaining: [], active: null },
])(
  'given three tabs, when choosing $action on an inactive tab, then only the expected tabs remain',
  async ({ action, remaining, active }) => {
    await renderThreeRepresentations();
    await openTabMenuWithMouse(getTab('Representation first-representation'));
    await userEvent.click(screen.getByRole('menuitem', { name: action, exact: true }));

    expect(getRepresentationTabs().map((tab) => tab.getAttribute('data-representationid'))).toEqual(remaining);
    if (active) {
      expect(screen.getByTestId(active)).not.toBeNull();
    } else {
      expect(screen.getByTestId('main-area')).not.toBeNull();
    }
  }
);

test('given the last tab, when opening its menu with the keyboard, then closing following tabs is disabled', async () => {
  await renderThreeRepresentations();
  const tab = getTab('Representation second-representation');
  await openTabMenuWithKeyboard(tab);
  expect(screen.getByRole('menuitem', { name: 'Close Tabs After' }).getAttribute('aria-disabled')).toBe('true');
  await userEvent.keyboard('{Escape}');
  expect(screen.queryByRole('menu')).toBeNull();
  expect(document.activeElement).toBe(tab);
});

test('given a tab, when pressing the context menu key, then its menu opens', async () => {
  await renderThreeRepresentations();
  getTab('Representation first-representation').focus();
  await userEvent.keyboard('{ContextMenu}');
  expect(screen.getByRole('menu')).not.toBeNull();
});

test('given a keyboard-opened tab menu, when the browser requests its native menu, then it is not displayed', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithKeyboard(getTab('Representation first-representation'));
  const menuItem = screen.getByRole('menuitem', { name: 'Close', exact: true });
  const contextMenuEvent = createEvent.contextMenu(menuItem);
  fireEvent(menuItem, contextMenuEvent);
  expect(contextMenuEvent.defaultPrevented).toBe(true);
  expect(screen.getByRole('menu')).not.toBeNull();
});

test('given the first tab, when opening its menu, then closing preceding tabs is disabled', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithMouse(getTab('Third representation'));
  expect(screen.getByRole('menuitem', { name: 'Close Tabs Before' }).getAttribute('aria-disabled')).toBe('true');
  expect(screen.getByRole('menuitem', { name: 'Close Tabs After' }).getAttribute('aria-disabled')).toBeNull();
});

test('given an active first tab, when closing the tabs before another tab, then that other tab is displayed', async () => {
  await renderThreeRepresentations();
  await userEvent.click(getTab('Third representation'));
  expect(screen.getByTestId('third-representation')).not.toBeNull();
  await openTabMenuWithMouse(getTab('Representation second-representation'));
  await userEvent.click(screen.getByRole('menuitem', { name: 'Close Tabs Before' }));
  expect(screen.queryByTestId('third-representation')).toBeNull();
  expect(screen.getByTestId('second-representation')).not.toBeNull();
});

test('given one tab, when opening its menu, then closing other tabs is disabled', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithMouse(getTab('Representation first-representation'));
  await userEvent.click(screen.getByRole('menuitem', { name: 'Close Others' }));
  await openTabMenuWithMouse(getTab('Representation first-representation'));
  expect(screen.getByRole('menuitem', { name: 'Close Others' }).getAttribute('aria-disabled')).toBe('true');
});

test.each([
  { target: 'first-representation', expected: 'second-representation' },
  { target: 'second-representation', expected: 'first-representation' },
])('given an active $target tab, when closing it, then $expected is displayed', async ({ target, expected }) => {
  await renderThreeRepresentations();
  const tab = getTab(`Representation ${target}`);
  await userEvent.click(tab);
  await openTabMenuWithMouse(tab);
  await userEvent.click(screen.getByRole('menuitem', { name: 'Close', exact: true }));
  expect(screen.getByTestId(expected)).not.toBeNull();
});

test('given a keyboard-opened tab menu, when closing its tab, then focus moves to the remaining selected tab', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithKeyboard(getTab('Representation second-representation'));
  await userEvent.keyboard('{Enter}');
  expect(screen.queryByTestId('second-representation')).toBeNull();
  expect(document.activeElement).toBe(getTab('Representation first-representation'));
});

test('given a keyboard-opened tab menu, when closing all tabs, then focus moves to the empty main area', async () => {
  await renderThreeRepresentations();
  await openTabMenuWithKeyboard(getTab('Representation second-representation'));
  await userEvent.keyboard('{End}{Enter}');
  expect(getRepresentationTabs()).toHaveLength(0);
  const mainArea = screen.getByTestId('workbench-main-area');
  expect(document.activeElement).toBe(mainArea);
  expect(screen.getByRole('region', { name: 'Main area' })).toBe(mainArea);
});
