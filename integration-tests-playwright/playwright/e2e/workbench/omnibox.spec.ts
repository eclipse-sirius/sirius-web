/*******************************************************************************
 * Copyright (c) 2024, 2026 Obeo.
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

import { expect, test } from '@playwright/test';
import { PlaywrightDiagram } from '../../helpers/PlaywrightDiagram';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightOmnibox } from '../../helpers/PlaywrightOmnibox';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';

test.describe('workbench - omnibox', () => {
  let projectId: string;
  let explorer: PlaywrightExplorer;
  let omnibox: PlaywrightOmnibox;

  test.beforeEach(async ({ page, request }) => {
    const project = await new PlaywrightProject(request).createProject('Playwright - Omnibox', 'flow-template');
    projectId = project.projectId;
    await page.goto(`/projects/${projectId}/edit/`);
    explorer = new PlaywrightExplorer(page);
    await explorer.createNewModel('robot', 'robot_flow');
    await expect(page.getByTestId('create-new-model')).not.toBeAttached();
    omnibox = new PlaywrightOmnibox(page);
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  const expectSelection = async (label: string) => {
    await expect(explorer.explorerLocator.getByTestId('selected')).toHaveAttribute('data-treeitemlabel', label);
  };

  test('when a result is selected, then the explorer, diagram and details update', async ({ page }) => {
    await explorer.expand('robot');
    await new PlaywrightDiagram(page).waitForInitialLayout(() =>
      explorer.createRepresentation('System', 'Topography', 'Topography')
    );

    await omnibox.openSearch(true);
    await omnibox.submitQuery('');
    await omnibox.selectResult('DSP');
    await expectSelection('DSP');
    await expect(page.locator('.react-flow__node.selected').filter({ hasText: 'DSP' })).toBeVisible();
    await expect(page.getByTestId('page-tab-DSP')).toBeVisible();
  });

  test('when a result is selected on project opening, then the explorer reveals it', async ({ page }) => {
    await page.reload();
    await expect(explorer.explorerLocator).toBeVisible();
    await omnibox.openSearch(true);
    await omnibox.submitQuery('');
    await omnibox.selectResult('DSP');
    await expectSelection('DSP');
  });

  test('when searches are repeated, then the last ten distinct queries can be replayed', async ({ page }) => {
    test.slow();
    const history = omnibox.omniboxLocator.getByTestId(/^Search '/);
    const search = async (query: string, historySize: number, hasResult = true) => {
      await omnibox.openSearch();
      await expect(history).toHaveCount(historySize);
      await omnibox.submitQuery(query);
      if (hasResult) {
        await omnibox.selectResult(query);
        await explorer.revealGlobalSelection();
        await expectSelection(query);
      } else {
        await expect(omnibox.omniboxLocator.getByTestId('omnibox-no-result')).toBeVisible();
        await page.keyboard.press('Escape');
        await expect(omnibox.omniboxLocator).not.toBeAttached();
      }
    };

    await search('Central_Unit', 0);
    await search('Wifi', 1);

    await omnibox.openSearch();
    await expect(history).toHaveCount(2);
    await omnibox.omniboxLocator.getByTestId("Search 'Central_Unit'").click();
    await omnibox.selectResult('Central_Unit');
    await explorer.revealGlobalSelection();
    await expectSelection('Central_Unit');

    await search('Central_Unit', 2);
    await search('System', 2);
    await search('Motion_Engine', 3);
    await search('invalidSearch', 4, false);
    await search('invalidSearch2', 5, false);
    await search('Radar_Capture', 6);
    await search('Back_Camera', 7);
    await search('Radar', 8);
    await search('Engine', 9);
    await search('GPU', 10);
    await search('DSP', 10);
  });
});
