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

import { DocumentTransform } from '@apollo/client';
import { InlineFragmentNode, Kind, visit } from 'graphql';

const projectSemanticDataDeletionFragment: InlineFragmentNode = {
  kind: Kind.INLINE_FRAGMENT,
  typeCondition: {
    kind: Kind.NAMED_TYPE,
    name: {
      kind: Kind.NAME,
      value: 'ProjectSemanticDataDeletionEventPayload',
    },
  },
  selectionSet: {
    kind: Kind.SELECTION_SET,
    selections: ['id'].map((name) => ({
      kind: Kind.FIELD,
      name: {
        kind: Kind.NAME,
        value: name,
      },
    })),
  },
};

export const editingContextEventDocumentTransform = new DocumentTransform((document) => {
  return visit(document, {
    FragmentDefinition(node) {
      if (node.name.value !== 'EditingContextEventPayloadFields') {
        return undefined;
      }
      const selections = node.selectionSet.selections;
      if (
        selections.some(
          (selection) =>
            selection.kind === Kind.INLINE_FRAGMENT &&
            selection.typeCondition?.name.value === 'ProjectSemanticDataDeletionEventPayload'
        )
      ) {
        return undefined;
      }
      return {
        ...node,
        selectionSet: {
          ...node.selectionSet,
          selections: [...selections, projectSemanticDataDeletionFragment],
        },
      };
    },
  });
});
