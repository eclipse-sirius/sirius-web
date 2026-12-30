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

// Set the browser's display scale so borders are rounded to physical pixels.
// Emulating deviceScaleFactor alone does not reproduce this rounding.
test.use({
  launchOptions: async ({ browserName }, use) => {
    await use(
      browserName === 'firefox'
        ? { firefoxUserPrefs: { 'layout.css.devPixelsPerPx': '1.5' } }
        : { args: ['--force-device-scale-factor=1.5'] }
    );
  },
  viewport: null,
});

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
    test(`when a ${type} node only contains a header at 150% display scale, then its background fills the node interior`, async ({
      page,
    }) => {
      expect(await page.evaluate(() => window.devicePixelRatio)).toBeCloseTo(1.5, 2);

      const node = new PlaywrightNode(page, name, type);
      const header = node.nodeStyleLocator.locator('div[aria-hidden="true"]');
      const background = header.locator(':scope > div');

      await expect(background).toHaveCSS('background-color', 'rgb(255, 0, 0)');
      await expect(background).toHaveCSS('top', '0px');
      await expect(background).toHaveCSS('left', '0px');
      await expect(background).toHaveCSS('right', '0px');
      await expect(header).toHaveCSS('overflow', 'hidden');

      const nodeInterior = await node.nodeStyleLocator.evaluate((element) => {
        const style = getComputedStyle(element);
        const borderTop = parseFloat(style.borderTopWidth);
        const borderBottom = parseFloat(style.borderBottomWidth);
        const borderLeft = parseFloat(style.borderLeftWidth);
        const borderRight = parseFloat(style.borderRightWidth);
        return {
          borderTop,
          borderBottom,
          width: parseFloat(style.width) - borderLeft - borderRight,
          height: parseFloat(style.height) - borderTop - borderBottom,
          topLeftRadius: Math.max(0, parseFloat(style.borderTopLeftRadius) - borderLeft),
          bottomRightRadius: Math.max(0, parseFloat(style.borderBottomRightRadius) - borderRight),
        };
      });

      // The fixture declares a 1px border. Check that the browser actually rounded it.
      expect(nodeInterior.borderTop).toBeGreaterThan(0);
      expect(nodeInterior.borderTop).not.toBe(1);
      expect(nodeInterior.borderBottom).toBeGreaterThan(0);
      expect(nodeInterior.borderBottom).not.toBe(1);

      const headerRadii = await header.evaluate((element) => {
        const style = getComputedStyle(element);
        return {
          topLeft: parseFloat(style.borderTopLeftRadius),
          bottomRight: parseFloat(style.borderBottomRightRadius),
        };
      });
      expect(headerRadii.topLeft).toBeCloseTo(nodeInterior.topLeftRadius, 2);
      expect(headerRadii.bottomRight).toBeCloseTo(nodeInterior.bottomRightRadius, 2);

      const backgroundSize = await background.evaluate((element) => {
        const style = getComputedStyle(element);
        return { width: parseFloat(style.width), height: parseFloat(style.height) };
      });

      expect(backgroundSize.width).toBeCloseTo(nodeInterior.width, 2);
      expect(backgroundSize.height).toBeCloseTo(nodeInterior.height, 2);
    });
  }
});
