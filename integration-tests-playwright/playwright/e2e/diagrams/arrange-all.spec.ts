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
import { expect, test } from '@playwright/test';
import { PlaywrightDiagram } from '../../helpers/PlaywrightDiagram';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightNode } from '../../helpers/PlaywrightNode';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';
import { PlaywrightWorkbench } from '../../helpers/PlaywrightWorkbench';
import { PlaywrightEdge } from '../../helpers/PlaywrightEdge';

test.describe('diagram - arrange all', () => {
  let projectId;
  test.beforeEach(async ({ page, request }) => {
    const project = await new PlaywrightProject(request).createProject('Flow', 'flow-template');
    projectId = project.projectId;

    await page.goto(`/projects/${projectId}/edit/`);
    await new PlaywrightWorkbench(page).performAction('Robot Flow');
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('Robot Flow');
    await new PlaywrightDiagram(page).waitForInitialLayout(() =>
      playwrightExplorer.createRepresentation('System', 'Topography', 'diagram')
    );
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when a arrange all is triggered, then a fit to screen is applied', async ({ page }) => {
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();
    const wifiNode = new PlaywrightNode(page, 'Wifi');
    await expect(wifiNode.nodeLocator).toBeInViewport();
    //move view port to hide some nodes
    await page.getByTestId('rf__wrapper').hover({ position: { x: 10, y: 10 } });
    await page.mouse.down();
    await page.mouse.move(10, 10, { steps: 2 });
    await page.mouse.up();

    await expect(wifiNode.nodeLocator).not.toBeInViewport();

    await page.getByTestId('arrange-all-main-button').click();

    await expect(wifiNode.nodeLocator).toBeInViewport();
  });

  test('when a arrange all is triggered, then pinned nodes are not moved', async ({ page }) => {
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();
    const wifiNode = new PlaywrightNode(page, 'Wifi');

    const reactFlowXYPositionBefore = await wifiNode.getReactFlowXYPosition('Wifi');

    await wifiNode.openPalette();
    await page.getByTestId('Pin - Tool').click();

    await wifiNode.openPalette();
    await expect(page.getByTestId('Unpin - Tool')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    const reactFlowXYPositionAfter = await wifiNode.getReactFlowXYPosition('Wifi', false);

    expect(reactFlowXYPositionAfter.y).toBe(reactFlowXYPositionBefore.y);
    expect(reactFlowXYPositionAfter.x).toBe(reactFlowXYPositionBefore.x);
  });

  test('when arrange all moves a selected node, then its creation handles follow it', async ({ page }) => {
    const diagram = new PlaywrightDiagram(page);
    const wifiNode = new PlaywrightNode(page, 'Wifi');
    await wifiNode.waitForAnimationToFinish();
    await diagram.waitForLayout(() => wifiNode.move({ x: 200, y: 100 }));
    await wifiNode.click();
    const positionBefore = await wifiNode.getNodePosition();
    await expect.poll(() => wifiNode.areCreationHandlesAligned()).toBe(true);

    await diagram.arrangeAll();

    // Keep the original selection: selecting the node again would recreate its handles and hide the regression.
    await expect.poll(() => wifiNode.getNodePosition()).not.toEqual(positionBefore);
    await expect.poll(() => wifiNode.areCreationHandlesAligned()).toBe(true);
  });
});

test.describe('diagram - arrange all', () => {
  let projectId;
  test.beforeEach(async ({ page, request }) => {
    await new PlaywrightProject(request).uploadProject(page, 'projectArrangeAllWithBorderNode.zip');
    await expect(page.locator('[data-testid^="explorer://"]')).toBeAttached();
    const url = page.url();
    const parts = url.split('/');
    const projectsIndex = parts.indexOf('projects');
    projectId = parts[projectsIndex + 1];
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when a arrange all is triggered on a digram with edge on border node, then the layout applied takes into account edge direction', async ({
    page,
  }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('arrange-direction');
    await playwrightExplorer.expand('Root');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => playwrightExplorer.select('diagram'));
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    const sourceNode = new PlaywrightNode(page, 'source');
    const targetNode = new PlaywrightNode(page, 'target');

    await targetNode.waitForAnimationToFinish();

    const sourcePosition = await sourceNode.getReactFlowXYPosition('source');
    const sourceSize = await sourceNode.getReactFlowSize('source', false);
    const targetPosition = await targetNode.getReactFlowXYPosition('target');
    expect(targetPosition.x).toBeGreaterThan(sourcePosition.x + sourceSize.width);
  });

  test('when a arrange all is triggered on a diagram with edge between child on parent node, then the layout applied without error', async ({
    page,
  }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('arrange-fail');
    await playwrightExplorer.expand('Root');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => playwrightExplorer.select('diagram'));
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    await expect(page.locator('#notistack-snackbar')).not.toBeAttached({ timeout: 2000 }); // no error
  });

  test('when a rect packing arrange all is triggered, then the layout is applied without error', async ({ page }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('arrange-fail');
    await playwrightExplorer.expand('Root');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => playwrightExplorer.select('diagram'));
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-menu-toggle').click();
    await page.getByTestId('arrange-all-elk-rect-packing').click();

    await expect(page.locator('#notistack-snackbar')).not.toBeAttached({ timeout: 2000 }); // no error
  });
});

test.describe('diagram - arrange all', () => {
  let projectId;
  test.beforeEach(async ({ page, request }) => {
    await new PlaywrightProject(request).uploadProject(page, 'projectArrangeAllWithEdgeParentChild.zip');
    await expect(page.locator('[data-testid^="explorer://"]')).toBeAttached();
    const url = page.url();
    const parts = url.split('/');
    const projectsIndex = parts.indexOf('projects');
    projectId = parts[projectsIndex + 1];
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when a arrange all is triggered on a diagram with an edge between a parent and its child, then the layout is applied without error', async ({
    page,
  }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('diagramParentToChild');
    await playwrightExplorer.expand('Root');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => playwrightExplorer.select('diagram'));
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    await expect(page.locator('#notistack-snackbar')).not.toBeAttached({ timeout: 2000 }); // no error
  });

  test('when a arrange all is triggered on a diagram with an edge between a child and its parent, then the layout is applied without error', async ({
    page,
  }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('diagramChildToParent');
    await playwrightExplorer.expand('Root');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => playwrightExplorer.select('diagram'));
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    await expect(page.locator('#notistack-snackbar')).not.toBeAttached({ timeout: 2000 }); // no error
  });
});

test.describe('diagram - arrange all', () => {
  let projectId;
  test.beforeEach(async ({ page, request }) => {
    await new PlaywrightProject(request).uploadProject(page, 'projectEdgeWithBendingPoints.zip');
    const playwrightExplorer = new PlaywrightExplorer(page);
    await playwrightExplorer.expand('Flow');
    await playwrightExplorer.expand('NewSystem');
    const url = page.url();
    const parts = url.split('/');
    const projectsIndex = parts.indexOf('projects');
    projectId = parts[projectsIndex + 1];
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when a oblique edge has one bending point, then arrange all removed it', async ({ page }) => {
    const playwrightExplorer = new PlaywrightExplorer(page);
    await new PlaywrightDiagram(page).waitForInitialLayout(() =>
      playwrightExplorer.select('ObliqueEdgeWithBendingPoints')
    );
    await expect(page.getByTestId('rf__wrapper')).toBeAttached();

    await page.getByTestId('arrange-all-main-button').click();

    const playwrightEdge = new PlaywrightEdge(page);
    await playwrightEdge.openPalette();
    await expect(page.getByTestId('Reset bending points - Tool')).not.toBeAttached();
  });
});
