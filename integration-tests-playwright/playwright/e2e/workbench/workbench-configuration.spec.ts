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
import { expect, test } from '@playwright/test';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';
import { PlaywrightWorkbench } from '../../helpers/PlaywrightWorkbench';
import {
  workbenchConfigurationWithClosedPanels,
  workbenchConfigurationWithExpandedPanels,
  workbenchConfigurationWithPapayaView,
  workbenchConfigurationWithQueryView,
  workbenchConfigurationWithSearchView,
} from './workbench-configuration.data';

test.describe('workbench configuration', () => {
  let projectId: string;

  test.beforeEach(async ({ request }) => {
    const project = await new PlaywrightProject(request).createProject('Flow', 'flow-template');
    projectId = project.projectId;
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when the configuration is null, then the default panels are displayed', async ({ page }) => {
    const workbench = await openProject(page, null);
    await workbench.expectDefaultPanels();
  });

  test('when a view is unavailable for the project, then its configuration is ignored', async ({ page }) => {
    const workbench = await openProject(page, workbenchConfigurationWithPapayaView);
    await workbench.expectExpandedPanel('right', ['Details']);
    await workbench.expectSelectedViews('right', [], ['Query', 'Related Views', 'Related Elements']);
    await expect(workbench.viewSelector('right', 'Papaya view')).not.toBeAttached();
  });

  test('when both panels are collapsed, then only configured icons are highlighted', async ({ page }) => {
    const workbench = await openProject(page, workbenchConfigurationWithClosedPanels);
    await workbench.expectCollapsedPanel('left');
    await workbench.expectSelectedViews('left', [], ['Explorer', 'Validation', 'Views']);
    await workbench.expectCollapsedPanel('right');
    await workbench.expectSelectedViews('right', ['Details', 'Query', 'Related Views', 'Related Elements']);
  });

  test('when both panels are expanded, then all configured views are active', async ({ page }) => {
    const workbench = await openProject(page, workbenchConfigurationWithExpandedPanels);
    await workbench.expectExpandedPanel('left', ['Explorer', 'Validation', 'Views']);
    await workbench.expectExpandedPanel('right', ['Details', 'Query', 'Related Views', 'Related Elements']);
  });

  test('when the Query view is configured, then it displays the expression', async ({ page }) => {
    const workbench = await openProject(page, workbenchConfigurationWithQueryView);
    await workbench.expectExpandedPanel('right', ['Query']);
    await expect(page.getByTestId('query-textfield').getByRole('textbox')).toHaveValue('aql:self');
  });

  test('when the Search view is configured, then it restores the search term and attribute option', async ({
    page,
  }) => {
    const workbench = await openProject(page, workbenchConfigurationWithSearchView);
    await workbench.expectExpandedPanel('left', ['Search']);
    await expect(page.getByTestId('search-textfield').getByRole('textbox')).toHaveValue('search term');
    await expect(page.getByTestId('search-in-attributes-toggle').locator('input')).toBeChecked();
  });

  const openProject = async (page: Page, configuration: WorkbenchConfiguration | null) => {
    const params = new URLSearchParams({ workbenchConfiguration: JSON.stringify(configuration) });
    await page.goto(`/projects/${projectId}/edit?${params}`);
    await expect(page.getByTestId('onboard-area')).toBeVisible();
    return new PlaywrightWorkbench(page);
  };
});
