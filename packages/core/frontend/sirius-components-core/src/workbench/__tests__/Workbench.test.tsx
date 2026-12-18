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
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createInstance } from 'i18next';
import { I18nextProvider } from 'react-i18next';
import { afterEach, expect, test, vi } from 'vitest';
import en from '../../../../../backend/sirius-components-collaborative/src/main/resources/i18n/en/sirius-components-core.json';
import fr from '../../../../../backend/sirius-components-collaborative/src/main/resources/i18n/fr/sirius-components-core.json';
import { Workbench } from '../Workbench';
import { RepresentationMetadata, WorkbenchConfiguration } from '../Workbench.types';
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

const renderThreeRepresentations = async (language: string = 'en'): Promise<void> => {
  const i18n = createInstance();
  await i18n.init({
    lng: language,
    resources: {
      en: { 'sirius-components-core': en },
      fr: { 'sirius-components-core': fr },
    },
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

test('given a French workbench, when opening a tab menu, then its actions are translated', async () => {
  await renderThreeRepresentations('fr');
  fireEvent.contextMenu(screen.getByTestId('representation-tab-Representation first-representation'));
  expect(screen.getAllByRole('menuitem').map((item) => item.textContent)).toEqual([
    'Fermer',
    'Fermer les autres',
    'Fermer les onglets après',
    'Fermer tout',
  ]);
  await userEvent.click(screen.getByRole('menuitem', { name: 'Fermer les autres' }));
  expect(screen.queryAllByRole('tab').filter((tab) => tab.hasAttribute('data-representationid'))).toHaveLength(1);
  expect(screen.getByTestId('first-representation')).not.toBeNull();
});

test.each([
  { action: 'Close', remaining: ['third-representation', 'second-representation'], active: 'second-representation' },
  { action: 'Close Others', remaining: ['first-representation'], active: 'first-representation' },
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
    fireEvent.contextMenu(screen.getByTestId('representation-tab-Representation first-representation'));
    await userEvent.click(screen.getByRole('menuitem', { name: action, exact: true }));

    const tabs = screen.queryAllByRole('tab').filter((tab) => tab.hasAttribute('data-representationid'));
    expect(tabs.map((tab) => tab.getAttribute('data-representationid'))).toEqual(remaining);
    if (active) {
      expect(screen.getByTestId(active)).not.toBeNull();
    } else {
      expect(screen.getByTestId('main-area')).not.toBeNull();
    }
  }
);

test('given the last tab, when opening its menu with the keyboard, then closing following tabs is disabled', async () => {
  await renderThreeRepresentations();
  const tab = screen.getByTestId('representation-tab-Representation second-representation');
  tab.focus();
  fireEvent.keyDown(tab, { key: 'F10', shiftKey: true });
  expect(screen.getByRole('menuitem', { name: 'Close Tabs After' }).getAttribute('aria-disabled')).toBe('true');
  await userEvent.keyboard('{Escape}');
  expect(screen.queryByRole('menu')).toBeNull();
  expect(document.activeElement).toBe(tab);
});

test('given one tab, when opening its menu, then closing other tabs is disabled', async () => {
  await renderThreeRepresentations();
  fireEvent.contextMenu(screen.getByTestId('representation-tab-Representation first-representation'));
  await userEvent.click(screen.getByRole('menuitem', { name: 'Close Others' }));
  fireEvent.contextMenu(screen.getByTestId('representation-tab-Representation first-representation'));
  expect(screen.getByRole('menuitem', { name: 'Close Others' }).getAttribute('aria-disabled')).toBe('true');
});

test.each([
  { target: 'first-representation', expected: 'second-representation' },
  { target: 'second-representation', expected: 'first-representation' },
])('given an active $target tab, when closing it, then $expected is displayed', async ({ target, expected }) => {
  await renderThreeRepresentations();
  const tab = screen.getByTestId(`representation-tab-Representation ${target}`);
  await userEvent.click(tab);
  fireEvent.contextMenu(tab);
  await userEvent.click(screen.getByRole('menuitem', { name: 'Close', exact: true }));
  expect(screen.getByTestId(expected)).not.toBeNull();
});

test('given a keyboard-opened tab menu, when closing its tab, then focus moves to the remaining selected tab', async () => {
  await renderThreeRepresentations();
  const tab = screen.getByTestId('representation-tab-Representation second-representation');
  tab.focus();
  fireEvent.keyDown(tab, { key: 'F10', shiftKey: true });
  await userEvent.keyboard('{Enter}');
  expect(screen.queryByTestId('second-representation')).toBeNull();
  expect(document.activeElement).toBe(screen.getByTestId('representation-tab-Representation first-representation'));
});

test('given a keyboard-opened tab menu, when closing all tabs, then focus moves to the empty main area', async () => {
  await renderThreeRepresentations();
  const tab = screen.getByTestId('representation-tab-Representation second-representation');
  tab.focus();
  fireEvent.keyDown(tab, { key: 'F10', shiftKey: true });
  await userEvent.keyboard('{End}{Enter}');
  expect(screen.queryAllByRole('tab').filter((entry) => entry.hasAttribute('data-representationid'))).toHaveLength(0);
  expect(document.activeElement).toBe(screen.getByTestId('main-area').parentElement);
});
