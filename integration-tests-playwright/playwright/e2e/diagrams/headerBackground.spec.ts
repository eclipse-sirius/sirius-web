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
import { PlaywrightDiagram } from '../../helpers/PlaywrightDiagram';
import { PlaywrightExplorer } from '../../helpers/PlaywrightExplorer';
import { PlaywrightNode } from '../../helpers/PlaywrightNode';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';

test.describe('diagram - header background', () => {
  let projectId: string;

  test.beforeEach(async ({ page, request }) => {
    const project = await new PlaywrightProject(request).createProject('header-background', 'blank-project');
    projectId = project.projectId;

    await page.goto(`/projects/${projectId}/edit`);
    const explorer = new PlaywrightExplorer(page);
    await explorer.uploadDocument('diagramNode.xml');
    await explorer.expand('diagramNode.xml');
    await new PlaywrightDiagram(page).waitForInitialLayout(() =>
      explorer.createRepresentation('Root', 'diagramNode - header background', 'Header background')
    );
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  for (const { type, name } of [
    { type: 'FreeForm', name: 'Node' },
    { type: 'List', name: 'List header' },
  ]) {
    test(`when a ${type} node only contains a header, then its background fills the node interior`, async ({
      page,
    }) => {
      const node = new PlaywrightNode(page, name, type);
      const header = node.nodeStyleLocator.locator('div[aria-hidden="true"]');
      const background = header.locator(':scope > div');

      await expect(background).toHaveCSS('background-color', 'rgb(255, 0, 0)');
      await expect(background).toHaveCSS('top', '0px');
      await expect(background).toHaveCSS('left', '0px');
      await expect(background).toHaveCSS('right', '0px');
      await expect(header).toHaveCSS('overflow', 'hidden');
      await expect(header).toHaveCSS('border-top-left-radius', '11px');
      await expect(header).toHaveCSS('border-bottom-right-radius', '11px');

      const nodeInterior = await node.nodeStyleLocator.evaluate((element) => {
        const style = getComputedStyle(element);
        return {
          width: parseFloat(style.width) - parseFloat(style.borderLeftWidth) - parseFloat(style.borderRightWidth),
          height: parseFloat(style.height) - parseFloat(style.borderTopWidth) - parseFloat(style.borderBottomWidth),
        };
      });
      const backgroundSize = await background.evaluate((element) => {
        const style = getComputedStyle(element);
        return { width: parseFloat(style.width), height: parseFloat(style.height) };
      });

      expect(backgroundSize.width).toBeCloseTo(nodeInterior.width, 2);
      expect(backgroundSize.height).toBeCloseTo(nodeInterior.height, 2);
    });
  }
});
