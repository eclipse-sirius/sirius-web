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
import { type Locator, type Page, expect } from '@playwright/test';

export class PlaywrightEdge {
  readonly page: Page;
  readonly edgeLocator: Locator;

  constructor(page: Page, index = 0) {
    this.page = page;
    this.edgeLocator = page.locator('[data-testid^="rf__edge-"]').nth(index);
  }

  async click() {
    await this.edgeLocator.click();
  }

  async controlClick() {
    await this.edgeLocator.click({ modifiers: ['ControlOrMeta'] });
  }

  async isSelected() {
    await expect(this.edgeLocator).toHaveClass(/selected/);
  }

  async isNotSelected() {
    await expect(this.edgeLocator).not.toHaveClass(/selected/);
  }

  async getEdgePath() {
    return await this.edgeLocator.locator('path').first().getAttribute('d');
  }

  getEdgeMidpoint(): Promise<{ x: number; y: number }> {
    return this.edgeLocator
      .locator('path')
      .first()
      .evaluate((element) => {
        const path = element as SVGPathElement;
        const midpoint = path.getPointAtLength(path.getTotalLength() / 2);
        return { x: midpoint.x, y: midpoint.y };
      });
  }

  areCreationHandlesAligned(tolerance: number = 1): Promise<boolean> {
    return this.edgeLocator.evaluate((element, tolerance) => {
      const edgeId = element.getAttribute('data-testid')?.slice('rf__edge-'.length);
      const path = element.querySelector<SVGPathElement>('path');
      const viewport = element.closest('.react-flow__viewport');
      const matrix = path?.getScreenCTM();
      if (!edgeId || !path || !viewport || !matrix) {
        return false;
      }
      const handles = viewport.querySelectorAll(`.react-flow__node[data-id^="handleNode_${edgeId}_"]`);
      if (handles.length !== 2) {
        return false;
      }
      const midpoint = path.getPointAtLength(path.getTotalLength() / 2).matrixTransform(matrix);
      const scale = new DOMMatrixReadOnly(window.getComputedStyle(viewport).transform).a;
      const offset = 20 * scale;
      const expectedPositions: Record<string, { x: number; y: number }> = {
        left: { x: midpoint.x - offset, y: midpoint.y },
        right: { x: midpoint.x + offset, y: midpoint.y },
        top: { x: midpoint.x, y: midpoint.y - offset },
        bottom: { x: midpoint.x, y: midpoint.y + offset },
      };
      return Array.from(handles).every((handle) => {
        const side = handle.getAttribute('data-id')?.slice(`handleNode_${edgeId}_`.length);
        const expectedPosition = side ? expectedPositions[side] : null;
        if (!expectedPosition) {
          return false;
        }
        const bounds = handle.getBoundingClientRect();
        return (
          Math.abs(bounds.x - expectedPosition.x) / scale < tolerance &&
          Math.abs(bounds.y - expectedPosition.y) / scale < tolerance
        );
      });
    }, tolerance);
  }

  async getEdgeStyle() {
    return this.edgeLocator.locator('.react-flow__edge-path').first();
  }

  async openPalette() {
    await this.edgeLocator.click({ button: 'right' });
  }

  async closePalette() {
    await this.page.getByTestId('Close-palette').click();
  }

  async getEdgeColor() {
    const path = this.edgeLocator.locator('path').first();
    return await path.evaluate((el) => {
      return window.getComputedStyle(el).getPropertyValue('stroke');
    });
  }
}
