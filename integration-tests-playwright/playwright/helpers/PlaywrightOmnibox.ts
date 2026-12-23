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

import { expect, type Locator, type Page } from '@playwright/test';

export class PlaywrightOmnibox {
  readonly page: Page;
  readonly omniboxLocator: Locator;

  constructor(page: Page) {
    this.page = page;
    this.omniboxLocator = page.getByTestId('omnibox');
  }

  async submitQuery(query: string) {
    const input = this.omniboxLocator.getByRole('textbox');
    await input.fill(query);
    const submit = this.omniboxLocator.getByTestId('submit-query-button');
    await expect(submit).toBeEnabled();
    await input.press('Enter');
    await expect(submit).toBeDisabled();
    await expect(this.omniboxLocator.getByTestId('fetch-omnibox-result')).not.toBeAttached();
  }

  async openSearch(submitCommand = false) {
    await this.page.keyboard.press('ControlOrMeta+k');
    await expect(this.omniboxLocator).toBeVisible();
    if (submitCommand) {
      await this.submitQuery('');
    }
    await this.omniboxLocator.getByTestId('Search').click();
  }

  async selectResult(label: string) {
    await this.omniboxLocator.getByTestId(label).click();
    await expect(this.omniboxLocator).not.toBeAttached();
  }
}
