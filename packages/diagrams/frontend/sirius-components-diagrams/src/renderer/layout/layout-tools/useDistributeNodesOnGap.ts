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
import { Edge, Node, useReactFlow } from '@xyflow/react';
import { useCallback } from 'react';
import { EdgeData, NodeData } from '../../DiagramRenderer.types';
import { DiagramNodeType } from '../../node/NodeTypes.types';
import { RawDiagram } from '../layout.types';
import { useLayout } from '../useLayout';
import { useSynchronizeLayoutData } from '../useSynchronizeLayoutData';
import { distributeNodes } from './distributeNodes';
import { UseDistributeNodesOnGapValue } from './useDistributeNodesOnGap.types';

export const useDistributeNodesOnGap = (): UseDistributeNodesOnGapValue => {
  const distributeNodesOnGap = (direction: 'horizontal' | 'vertical') => {
    const { getNodes, getEdges, setNodes } = useReactFlow<Node<NodeData>, Edge<EdgeData>>();
    const { synchronizeLayoutData } = useSynchronizeLayoutData();

    const { layout } = useLayout();

    return useCallback((selectedNodeIds: string[]) => {
      const selectedNodes: Node<NodeData>[] = getNodes().filter((node) => selectedNodeIds.includes(node.id));
      const firstParent = selectedNodes[0]?.parentId;
      const sameParent: boolean = selectedNodes.reduce(
        (isSameParent, node) => isSameParent && node.parentId === firstParent,
        true
      );
      if (selectedNodes.length < 3 || !sameParent) {
        return;
      }

      const updatedNodes = distributeNodes(getNodes(), selectedNodeIds, direction);
      const diagramToLayout: RawDiagram = {
        nodes: [...updatedNodes] as Node<NodeData, DiagramNodeType>[],
        edges: getEdges(),
      };
      layout(diagramToLayout, diagramToLayout, null, 'UNDEFINED', (laidOutDiagram) => {
        setNodes(laidOutDiagram.nodes);
        const finalDiagram: RawDiagram = {
          nodes: laidOutDiagram.nodes,
          edges: laidOutDiagram.edges,
        };
        synchronizeLayoutData(crypto.randomUUID(), 'layout', finalDiagram, 'UNCHANGED');
      });
    }, []);
  };

  const distributeGapHorizontally = distributeNodesOnGap('horizontal');
  const distributeGapVertically = distributeNodesOnGap('vertical');

  return {
    distributeGapHorizontally,
    distributeGapVertically,
  };
};
