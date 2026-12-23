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
import { expect, type Page } from '@playwright/test';

type Side = 'left' | 'right';

export class PlaywrightWorkbench {
  readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  async performAction(actionLabel: string) {
    await this.page
      .locator('[data-testid="onboard-area"]')
      .locator('[data-testid="actions"]')
      .getByText(new RegExp('^' + actionLabel + '$', 'i'))
      .click();
  }

  async expectSelectedViews(side: Side, selected: string[], unselected: string[] = []) {
    for (const title of selected) {
      await expect(this.viewSelector(side, title)).toHaveClass(/viewSelectorIconSelected(Left|Right)/);
    }
    for (const title of unselected) {
      await expect(this.viewSelector(side, title)).toHaveClass(/viewSelectorIcon(Left|Right)/);
    }
  }

  async expectDefaultPanels() {
    await this.expectExpandedPanel('left', ['Explorer']);
    await this.expectExpandedPanel('right', ['Details']);
  }

  async expectExpandedPanel(side: Side, views: string[]) {
    await expect(this.page.locator(`#${side}`)).toBeVisible();
    for (const title of views) {
      await expect(this.page.getByTestId(`site-${side}`).getByTestId(`view-${title}`)).toBeVisible();
    }
    await this.expectSelectedViews(side, views);
  }

  async expectCollapsedPanel(side: Side) {
    await expect(this.page.locator(`#${side}`)).toHaveCSS('width', '0px');
    await expect(this.page.getByTestId(`site-${side}`)).toHaveCount(0);
  }

  viewSelector(side: Side, title: string) {
    return this.page.getByTestId(`sidebar-${side}`).getByTestId(`viewselector-${title}`);
  }
}
