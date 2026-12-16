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
import { gql, useMutation } from '@apollo/client';
import { useDeletionConfirmationDialog, useMultiToast } from '@eclipse-sirius/sirius-components-core';
import {
  GQLDeleteTreeItemData,
  GQLDeleteTreeItemInput,
  GQLDeleteTreeItemVariables,
  UseDeleteTreeItemValue,
} from './useDeleteTreeItem.types';

const deleteTreeItemMutation = gql`
  mutation deleteTreeItem($input: DeleteTreeItemInput!) {
    deleteTreeItem(input: $input) {
      __typename
      ... on SuccessPayload {
        messages {
          body
          level
        }
      }
      ... on ErrorPayload {
        messages {
          body
          level
        }
      }
    }
  }
`;

export const useDeleteTreeItem = (): UseDeleteTreeItemValue => {
  const { showDeletionConfirmation } = useDeletionConfirmationDialog();
  const { addMessages, addErrorMessage } = useMultiToast();
  // The menu can unmount before confirmation, so report directly from the mutation callbacks.
  const [rawDeleteTreeItem, { loading }] = useMutation<GQLDeleteTreeItemData, GQLDeleteTreeItemVariables>(
    deleteTreeItemMutation,
    {
      onCompleted: ({ deleteTreeItem }) => {
        if (deleteTreeItem.messages) {
          addMessages(deleteTreeItem.messages);
        }
      },
      onError: (error) => {
        addErrorMessage(error.message);
      },
    }
  );

  const deleteTreeItem = (
    editingContextId: string,
    treeId: string,
    treeItemId: string,
    onConfirm: () => void
  ): void => {
    showDeletionConfirmation(() => {
      const input: GQLDeleteTreeItemInput = {
        id: crypto.randomUUID(),
        editingContextId,
        representationId: treeId,
        treeItemId,
      };
      rawDeleteTreeItem({ variables: { input } });
      onConfirm();
    });
  };

  return { deleteTreeItem, loading };
};
