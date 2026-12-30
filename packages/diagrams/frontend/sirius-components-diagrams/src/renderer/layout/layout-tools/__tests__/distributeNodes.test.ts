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
import { Node } from '@xyflow/react';
import { describe, expect, it } from 'vitest';
import { NodeData } from '../../../DiagramRenderer.types';
import { distributeNodes } from '../distributeNodes';

const createNode = (id: string, x: number, y: number, pinned: boolean = false): Node<NodeData> => ({
  id,
  position: { x, y },
  width: 50,
  height: 50,
  data: { pinned } as NodeData,
});

const getPositions = (nodes: Node<NodeData>[], axis: 'x' | 'y') =>
  Object.fromEntries(nodes.map((node) => [node.id, node.position[axis]]));

describe('distributeNodes', () => {
  it('distributes the nodes vertically when their order is different from their visual order', () => {
    const nodes = [createNode('D', 0, 450), createNode('C', 10, 200), createNode('B', 20, 70), createNode('A', 30, 0)];

    const distributedNodes = distributeNodes(nodes, ['A', 'B', 'C', 'D'], 'vertical');

    expect(getPositions(distributedNodes, 'y')).toEqual({ A: 0, B: 150, C: 300, D: 450 });
    expect(getPositions(distributedNodes, 'x')).toEqual({ A: 30, B: 20, C: 10, D: 0 });
  });

  it('distributes the nodes horizontally when their order is different from their visual order', () => {
    const nodes = [createNode('D', 450, 0), createNode('C', 200, 10), createNode('B', 70, 20), createNode('A', 0, 30)];

    const distributedNodes = distributeNodes(nodes, ['A', 'B', 'C', 'D'], 'horizontal');

    expect(getPositions(distributedNodes, 'x')).toEqual({ A: 0, B: 150, C: 300, D: 450 });
    expect(getPositions(distributedNodes, 'y')).toEqual({ A: 30, B: 20, C: 10, D: 0 });
  });

  it('does not move the pinned nodes and the nodes which are not selected', () => {
    const nodes = [
      createNode('Other', 0, 100),
      createNode('D', 0, 450),
      createNode('C', 0, 200),
      createNode('B', 0, 70, true),
      createNode('A', 0, 0),
    ];

    const distributedNodes = distributeNodes(nodes, ['A', 'B', 'C', 'D'], 'vertical');

    expect(getPositions(distributedNodes, 'y')).toEqual({ A: 0, B: 70, C: 220, D: 450, Other: 100 });
  });

  it('does not modify the given nodes', () => {
    const nodes = [createNode('C', 0, 450), createNode('B', 0, 70), createNode('A', 0, 0)];

    distributeNodes(nodes, ['A', 'B', 'C'], 'vertical');

    expect(getPositions(nodes, 'y')).toEqual({ A: 0, B: 70, C: 450 });
  });
});
