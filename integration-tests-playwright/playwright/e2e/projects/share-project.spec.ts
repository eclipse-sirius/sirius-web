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
import { expect, type Page, test } from '@playwright/test';
import { PlaywrightDetails } from '../../helpers/PlaywrightDetails';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';

const getSharedUrl = async (page: Page): Promise<URL> => {
  await page.getByTestId('navigation-bar').getByTestId('more').click();
  await page.getByTestId('share-project').click();
  const url = new URL(await page.getByTestId('share-path').innerText());
  expect(url.origin).toBe(new URL(page.url()).origin);
  expect(url.searchParams.has('workbenchConfiguration')).toBe(true);
  return url;
};

test.describe('share project', () => {
  let projectId: string;

  test.beforeEach(async ({ page, request }) => {
    test.slow();

    const project = await new PlaywrightProject(request).createProject('Flow', 'flow-template');
    projectId = project.projectId;
    await page.goto(`/projects/${projectId}/edit`);
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when no representation is open, then the shared link opens the project without a representation', async ({
    page,
    browser,
  }) => {
    const url = await getSharedUrl(page);
    expect(url.pathname).toBe(`/projects/${projectId}/edit`);

    const recipient = await browser.newPage();
    await recipient.goto(url.href);
    await expect(await new PlaywrightExplorer(recipient).getTreeItemLabel('Flow')).toBeVisible();
    await expect(recipient.getByTestId(/^representation-tab-/)).toHaveCount(0);
    await recipient.close();
  });

  test('when opening a shared link, then the open tabs, active representation and selection are restored', async ({
    page,
    browser,
  }) => {
    const explorer = new PlaywrightExplorer(page);
    await explorer.expand('Flow');
    await explorer.expand('NewSystem');
    await explorer.select('Topography');
    const firstTab = page.getByTestId('representation-tab-Topography');
    await expect(firstTab).toBeVisible();
    const firstRepresentationId = await firstTab.getAttribute('data-representationid');
    await explorer.createRepresentation('NewSystem', 'Topography unsynchronized', 'Second diagram');
    const activeTab = page.getByTestId('representation-tab-Second diagram');
    await expect(activeTab).toHaveAttribute('data-testselected', 'true');
    await explorer.select('DataSource1');
    await expect(new PlaywrightDetails(page).detailsLocator.getByTestId('input-Name')).toHaveValue('DataSource1');

    const url = await getSharedUrl(page);

    const recipient = await browser.newPage();
    await recipient.goto(url.href);
    await expect(recipient.getByTestId('navbar-title')).toHaveText('Flow');
    await expect(recipient.getByTestId('representation-tab-Topography')).toBeVisible();
    await expect(recipient.getByTestId('representation-tab-Second diagram')).toHaveAttribute(
      'data-testselected',
      'true'
    );
    await expect(new PlaywrightDetails(recipient).detailsLocator.getByTestId('input-Name')).toHaveValue('DataSource1');
    await expect(recipient.getByTestId('onboard-area')).not.toBeAttached();
    await expect(recipient.locator('[data-representation-kind="diagram"]')).toHaveAttribute(
      'data-representation-label',
      'Second diagram'
    );
    await recipient.close();
  });
});
