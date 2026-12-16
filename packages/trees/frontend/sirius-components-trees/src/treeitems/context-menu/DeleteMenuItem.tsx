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
import DeleteIcon from '@mui/icons-material/Delete';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListItemText from '@mui/material/ListItemText';
import MenuItem from '@mui/material/MenuItem';
import { useTranslation } from 'react-i18next';
import { DeleteMenuItemProps } from './DeleteMenuItem.types';
import { useDeleteTreeItem } from './useDeleteTreeItem';

export const DeleteMenuItem = ({ editingContextId, treeId, item, readOnly, onClick }: DeleteMenuItemProps) => {
  const { deleteTreeItem, loading } = useDeleteTreeItem();
  const { t } = useTranslation('sirius-components-trees', { keyPrefix: 'deleteMenuItem' });

  const handleDelete = (): void => {
    deleteTreeItem(editingContextId, treeId, item.id, onClick);
  };

  if (!item.deletable) {
    return null;
  }
  return (
    <MenuItem key="delete-tree-item" onClick={handleDelete} data-testid="delete" disabled={readOnly || loading}>
      <ListItemIcon>
        <DeleteIcon fontSize="small" />
      </ListItemIcon>
      <ListItemText primary={t('delete')} />
    </MenuItem>
  );
};
