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
import { PlaywrightEdge } from '../../helpers/PlaywrightEdge';
import { PlaywrightDiagram } from '../../helpers/PlaywrightDiagram';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightNode } from '../../helpers/PlaywrightNode';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';

test.describe('diagram - direct edit', () => {
  let projectId;
  test.beforeEach(async ({ page, request }) => {
    await page.addInitScript(() => {
      // @ts-expect-error: we use a variable in the DOM to disable `fitView` functionality for Cypress tests.
      window.document.DEACTIVATE_FIT_VIEW_FOR_CYPRESS_TESTS = true;
    });

    const project = await new PlaywrightProject(request).createProject('Flow', 'flow-template');
    projectId = project.projectId;

    await page.goto(`/projects/${projectId}/edit`);

    const explorer = await new PlaywrightExplorer(page);
    await explorer.expand('Flow');
    await explorer.expand('NewSystem');
    const representationItem = await explorer.getTreeItemLabel('Topography');
    await new PlaywrightDiagram(page).waitForInitialLayout(() => representationItem.click());
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when a new node is created, then we can use direct edit', async ({ page }) => {
    await page.getByTestId('rf__wrapper').click({ button: 'right', position: { x: 250, y: 250 } });
    await expect(page.getByTestId('Palette')).toBeAttached();
    await page.getByTestId('toolSection-Creation Tools').click();
    await page.getByTestId('tool-Composite Processor').click();
    const playwrightNode = new PlaywrightNode(page, 'CompositeProcessor2');
    await expect(playwrightNode.nodeLocator).toBeAttached();
    await playwrightNode.click();
    await page.keyboard.type('Edited');
    await page.keyboard.press('Enter');
    await expect(playwrightNode.nodeLocator).not.toBeAttached();
    const editedNode = new PlaywrightNode(page, 'Edited');
    await expect(editedNode.nodeLocator).toBeAttached();
  });

  test('when a new node is created, then we can start direct edit by typing specials characters', async ({ page }) => {
    await page.getByTestId('rf__wrapper').click({ button: 'right', position: { x: 250, y: 250 } });
    await expect(page.getByTestId('Palette')).toBeAttached();
    await page.getByTestId('toolSection-Creation Tools').click();
    await page.getByTestId('tool-Composite Processor').click();
    const playwrightNode = new PlaywrightNode(page, 'CompositeProcessor2');
    await expect(playwrightNode.nodeLocator).toBeAttached();

    await playwrightNode.click();
    await page.keyboard.type('=');
    await page.keyboard.press('Enter');
    await expect(playwrightNode.nodeLocator).not.toBeAttached();
    const editedNode = new PlaywrightNode(page, '=');
    await expect(editedNode.nodeLocator).toBeAttached();

    await editedNode.click();
    await page.keyboard.type('$');
    await page.keyboard.press('Enter');
    await expect(editedNode.nodeLocator).not.toBeAttached();
    const dollarNode = new PlaywrightNode(page, '$');
    await expect(dollarNode.nodeLocator).toBeAttached();

    await dollarNode.click();
    await page.keyboard.type('~');
    await page.keyboard.press('Enter');
    await expect(dollarNode.nodeLocator).not.toBeAttached();
    const tildeNode = new PlaywrightNode(page, '~');
    await expect(tildeNode.nodeLocator).toBeAttached();
  });

  test('when typing in the zoom menu, then the selected node does not enter direct edit', async ({ page }) => {
    const node = new PlaywrightNode(page, 'DataSource1');
    await node.click();
    await page.getByTestId('zoom-level').click();
    await page.keyboard.press('2');
    await expect(page.getByTestId('zoom-level-200')).toBeFocused();
    await expect(page.getByTestId('name-edit')).not.toBeAttached();
    await page.keyboard.press('Enter');
    await expect(page.getByTestId('zoom-level')).toHaveText('200%');
  });

  test('when opening the palette on a node, then we can use direct edit with the quicktool', async ({ page }) => {
    const playwrightNode = new PlaywrightNode(page, 'DataSource1');
    await playwrightNode.openPalette();
    await page.getByTestId('Palette').getByTestId('Edit - Tool').click();
    await expect(page.getByTestId('Palette')).toBeHidden();
    await expect(page.getByTestId('name-edit')).toBeAttached();
    const nameEdit = page.getByTestId('name-edit').getByRole('textbox');
    await expect(nameEdit).toHaveValue('DataSource1');
    await nameEdit.fill('Edited');
    await page.keyboard.press('Enter');
    await expect(page.getByTestId('name-edit')).not.toBeAttached();
    const editedNode = new PlaywrightNode(page, 'Edited');
    await expect(editedNode.nodeLocator).toBeAttached();
  });

  test('when opening the palette on an edge, then we can use direct edit with the quicktool', async ({ page }) => {
    await expect(page.getByTestId('Label - 6')).toBeAttached();
    const playwrightEdge = new PlaywrightEdge(page);
    await playwrightEdge.openPalette();
    await page.getByTestId('Palette').getByTestId('Edit - Tool').click();
    await expect(page.getByTestId('Palette')).toBeHidden();
    await expect(page.getByTestId('name-edit')).toBeAttached();
    const nameEdit = page.getByTestId('name-edit').getByRole('textbox');
    await expect(nameEdit).toHaveValue('6');
    await nameEdit.fill('10');
    await page.keyboard.press('Enter');
    await expect(page.getByTestId('name-edit')).not.toBeAttached();
    await expect(page.getByTestId('Label - 10')).toBeAttached();
  });

  test('when direct edit is triggered, then the direct edit component background is white', async ({ page }) => {
    const playwrightNode = new PlaywrightNode(page, 'DataSource1');
    await playwrightNode.openPalette();
    await page.getByTestId('Palette').getByTestId('Edit - Tool').click();
    await expect(page.getByTestId('Palette')).toBeHidden();
    await expect(page.getByTestId('name-edit')).toBeAttached();
    await expect(page.getByTestId('name-edit')).toHaveCSS('background-color', 'rgb(255, 255, 255)');
  });
});
