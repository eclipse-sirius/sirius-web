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
import { NodeData } from '../../DiagramRenderer.types';

/**
 * Distributes the selected nodes so that the gaps between them are equal. The first and the last selected nodes, and
 * the pinned nodes, are not moved.
 *
 * The new positions are computed by following the visual order of the selected nodes, since the position of a node
 * depends on the new position of the previous one. This order can be different from the order of the given nodes.
 */
export const distributeNodes = (
  nodes: Node<NodeData>[],
  selectedNodeIds: string[],
  direction: 'horizontal' | 'vertical'
): Node<NodeData>[] => {
  const axis = direction === 'horizontal' ? 'x' : 'y';
  const getSize = (node: Node<NodeData>): number => (direction === 'horizontal' ? node.width : node.height) ?? 0;

  const selectedNodes = nodes
    .filter((node) => selectedNodeIds.includes(node.id))
    .sort((node1, node2) => node1.position[axis] - node2.position[axis]);
  const firstNode = selectedNodes[0];
  const lastNode = selectedNodes[selectedNodes.length - 1];
  if (!firstNode || !lastNode || selectedNodes.length < 3) {
    return nodes;
  }

  const intermediateNodes = selectedNodes.slice(1, -1);
  const totalSize = intermediateNodes.reduce((total, node) => total + getSize(node), 0);
  const availableSpace = lastNode.position[axis] - firstNode.position[axis] - getSize(firstNode) - totalSize;
  const gap = availableSpace / (selectedNodes.length - 1);

  const newPositions = new Map<string, number>();
  let nextPosition = firstNode.position[axis] + getSize(firstNode) + gap;
  intermediateNodes.forEach((node) => {
    const newPosition = node.data.pinned ? node.position[axis] : nextPosition;
    newPositions.set(node.id, newPosition);
    nextPosition = newPosition + getSize(node) + gap;
  });

  return nodes.map((node) => {
    const newPosition = newPositions.get(node.id);
    if (newPosition === undefined) {
      return node;
    }
    return { ...node, position: { ...node.position, [axis]: newPosition } };
  });
};
