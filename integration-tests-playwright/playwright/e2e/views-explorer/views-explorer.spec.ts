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
import { expect, test, type Page } from '@playwright/test';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';

const openWithExpandedDepth = async (page: Page, projectId: string, defaultExpandedDepth: unknown) => {
  const workbenchConfiguration = {
    workbenchPanels: [{ id: 'left', views: [{ id: 'views-explorer', isActive: true, defaultExpandedDepth }] }],
  };
  const parameter = encodeURIComponent(JSON.stringify(workbenchConfiguration));
  await page.goto(`/projects/${projectId}/edit?workbenchConfiguration=${parameter}`);
};

test.describe('views explorer', () => {
  let projectId: string;

  test.beforeEach(async ({ request }) => {
    const project = await new PlaywrightProject(request).createProject('Studio', 'studio-template');
    projectId = project.projectId;
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when no depth is specified, then the tree is collapsed', async ({ page }) => {
    await page.goto(`/projects/${projectId}/edit`);
    await page.getByTestId('viewselector-Views').click();

    const treeItems = page.getByTestId('viewsexplorer://').locator('[data-treeitemid]');
    await expect(treeItems.first()).toBeVisible();
    await expect(treeItems.and(page.locator('[data-expanded="true"]'))).toHaveCount(0);
  });

  test('when a depth of 1 is specified, then only the representation kinds are expanded', async ({ page }) => {
    await openWithExpandedDepth(page, projectId, 1);

    const tree = page.getByTestId('viewsexplorer://');
    const kind = tree.locator('[data-treeitemkind="siriusWeb://representationKind"]').first();
    const type = tree.locator('[data-treeitemkind="siriusWeb://representationDescriptionType"]').first();
    await expect(kind).toHaveAttribute('data-expanded', 'true');
    await expect(type).toHaveAttribute('data-expanded', 'false');
  });

  test('when a depth of 2 is specified, then the representations are visible and a collapsed group stays collapsed', async ({
    page,
  }) => {
    await openWithExpandedDepth(page, projectId, 2);

    const tree = page.getByTestId('viewsexplorer://');
    const kind = tree.locator('[data-treeitemkind="siriusWeb://representationKind"]').first();
    const type = tree.locator('[data-treeitemkind="siriusWeb://representationDescriptionType"]').first();
    const representation = tree.locator('[data-treeitemkind^="siriusComponents://representation"]').first();
    await expect(representation).toBeVisible();

    await type.dblclick();
    await expect(type).toHaveAttribute('data-expanded', 'false');

    // Collapsing and expanding the parent refreshes the tree, the collapsed group must not be expanded again
    await kind.dblclick();
    await expect(kind).toHaveAttribute('data-expanded', 'false');
    await kind.dblclick();
    await expect(kind).toHaveAttribute('data-expanded', 'true');
    await expect(type).toHaveAttribute('data-expanded', 'false');
  });

  test('when the depth is greater than the depth of the tree, then the representations are visible', async ({
    page,
  }) => {
    await openWithExpandedDepth(page, projectId, 2147483647);

    const tree = page.getByTestId('viewsexplorer://');
    await expect(tree.locator('[data-treeitemkind^="siriusComponents://representation"]').first()).toBeVisible();
  });

  test('when the depth is invalid, then the tree is collapsed and can be expanded manually', async ({ page }) => {
    await openWithExpandedDepth(page, projectId, 'invalid');

    const tree = page.getByTestId('viewsexplorer://');
    const kind = tree.locator('[data-treeitemkind="siriusWeb://representationKind"]').first();
    const type = tree.locator('[data-treeitemkind="siriusWeb://representationDescriptionType"]').first();
    await expect(kind).toHaveAttribute('data-expanded', 'false');

    await kind.dblclick();
    await type.dblclick();
    await expect(tree.locator('[data-treeitemkind^="siriusComponents://representation"]').first()).toBeVisible();
  });

  test('when the workbench is shared while the view is hidden, then the depth is preserved', async ({ page }) => {
    await openWithExpandedDepth(page, projectId, 1);
    await expect(page.getByTestId('viewsexplorer://')).toBeVisible();
    await page.getByTestId('viewselector-Views').click();
    await expect(page.getByTestId('viewsexplorer://')).toHaveCount(0);

    await page.getByTestId('more').click();
    await page.getByTestId('share-project').click();
    const sharedUrl = new URL(await page.getByTestId('share-path').innerText());
    const workbenchConfiguration = JSON.parse(sharedUrl.searchParams.get('workbenchConfiguration') ?? '{}');
    const views = workbenchConfiguration.workbenchPanels.flatMap((panel) => panel.views);
    expect(views).toContainEqual({ id: 'views-explorer', isActive: false, defaultExpandedDepth: 1 });
  });
});

test.describe('views explorer - papaya', () => {
  let projectId: string;

  test.beforeEach(async ({ request }) => {
    const project = await new PlaywrightProject(request).createProject('views-explorer', 'papaya-empty');
    projectId = project.projectId;
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when the first representation is created, then it is visible with the depth specified by the backend', async ({
    page,
  }) => {
    await page.goto(`/projects/${projectId}/edit`);
    const explorer = new PlaywrightExplorer(page);
    await explorer.uploadDocument('diagramPapayaClassNode.xml');
    await explorer.expand('diagramPapayaClassNode.xml');
    await explorer.expand('Project');
    await expect(page.getByTestId('viewsexplorer://')).toHaveCount(0);

    await explorer.createRepresentation('Component', 'Class Diagram', 'diagram');

    await expect(page.getByTestId('viewsexplorer://').locator('[data-treeitemlabel="diagram"]')).toBeVisible();
  });
});
