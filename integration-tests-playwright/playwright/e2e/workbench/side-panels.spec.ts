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
import { test } from '@playwright/test';
import { PlaywrightProject } from '../../helpers/PlaywrightProject';
import { PlaywrightWorkbench } from '../../helpers/PlaywrightWorkbench';

test('when opening the Papaya Java library, then Explorer and Details are active', async ({ page }) => {
  await page.goto('/libraries/papaya/java/0.0.1');
  await new PlaywrightWorkbench(page).expectDefaultPanels();
});

test.describe('project side panels', () => {
  let projectId: string;
  let workbench: PlaywrightWorkbench;

  test.beforeEach(async ({ page, request }) => {
    const project = await new PlaywrightProject(request).createProject('Flow', 'flow-template');
    projectId = project.projectId;
    await page.goto(`/projects/${projectId}/edit`);
    workbench = new PlaywrightWorkbench(page);
  });

  test.afterEach(async ({ request }) => {
    await new PlaywrightProject(request).deleteProject(projectId);
  });

  test('when opening a project, then Explorer and Details are active', async () => {
    await workbench.expectDefaultPanels();
  });

  test('when selecting additional views, then the panels stay expanded and the active icons are highlighted', async () => {
    await workbench.expectDefaultPanels();
    await workbench.viewSelector('left', 'Validation').click();
    await workbench.expectExpandedPanel('left', ['Explorer', 'Validation']);

    await workbench.viewSelector('right', 'Query').click();
    await workbench.expectExpandedPanel('right', ['Details', 'Query']);
    await workbench.expectSelectedViews('right', [], ['Related Views', 'Related Elements']);

    await workbench.viewSelector('right', 'Related Views').click();
    await workbench.expectExpandedPanel('right', ['Details', 'Query', 'Related Views']);
    await workbench.expectSelectedViews('right', [], ['Related Elements']);

    await workbench.viewSelector('right', 'Related Elements').click();
    await workbench.expectExpandedPanel('right', ['Details', 'Query', 'Related Views', 'Related Elements']);
  });

  test('when clicking the only active view twice, then its panel collapses and reopens', async () => {
    await workbench.viewSelector('left', 'Explorer').click();
    await workbench.expectCollapsedPanel('left');
    await workbench.viewSelector('left', 'Explorer').click();
    await workbench.expectExpandedPanel('left', ['Explorer']);

    await workbench.viewSelector('right', 'Details').click();
    await workbench.expectCollapsedPanel('right');
    await workbench.viewSelector('right', 'Details').click();
    await workbench.expectExpandedPanel('right', ['Details']);
  });

  test('when selecting a different view in a collapsed panel, then the panel opens with that view', async () => {
    await workbench.viewSelector('left', 'Explorer').click();
    await workbench.expectCollapsedPanel('left');
    await workbench.viewSelector('left', 'Validation').click();
    await workbench.expectExpandedPanel('left', ['Validation']);

    await workbench.viewSelector('right', 'Details').click();
    await workbench.expectCollapsedPanel('right');
    await workbench.viewSelector('right', 'Query').click();
    await workbench.expectExpandedPanel('right', ['Query']);
  });
});
