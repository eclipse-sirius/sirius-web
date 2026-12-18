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
import Menu from '@mui/material/Menu';
import MenuItem from '@mui/material/MenuItem';
import Tab from '@mui/material/Tab';
import { KeyboardEvent, MouseEvent, useId, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  RepresentationNavigationTabProps,
  RepresentationNavigationTabState,
} from './RepresentationNavigationTab.types';
import { RepresentationMetadata } from './Workbench.types';

export const RepresentationNavigationTab = ({
  representation,
  representations,
  onCloseRepresentations,
  ...tabProps
}: RepresentationNavigationTabProps) => {
  const { t } = useTranslation('sirius-components-core', { keyPrefix: 'representationNavigationTab' });
  const [state, setState] = useState<RepresentationNavigationTabState>({ anchor: null, position: null });
  const menuId = useId();
  const open = state.anchor !== null;

  const onContextMenu = (event: MouseEvent<HTMLElement>): void => {
    event.preventDefault();
    event.stopPropagation();
    setState({ anchor: event.currentTarget, position: { top: event.clientY, left: event.clientX } });
  };

  const onKeyDown = (event: KeyboardEvent<HTMLElement>): void => {
    if (event.key === 'ContextMenu' || (event.shiftKey && event.key === 'F10')) {
      event.preventDefault();
      event.stopPropagation();
      setState({ anchor: event.currentTarget, position: null });
    }
  };

  const onClose = (): void => {
    setState({ anchor: null, position: null });
  };

  const closeRepresentations = (entries: RepresentationMetadata[]): void => {
    onClose();
    onCloseRepresentations(entries);
  };

  return (
    <>
      <Tab
        {...tabProps}
        onContextMenu={onContextMenu}
        onKeyDown={onKeyDown}
        aria-haspopup="menu"
        aria-keyshortcuts="Shift+F10"
        aria-expanded={open ? true : undefined}
      />
      <Menu
        id={menuId}
        slotProps={{ list: { 'aria-labelledby': tabProps.id } }}
        anchorEl={state.anchor}
        anchorReference={state.position ? 'anchorPosition' : 'anchorEl'}
        anchorPosition={state.position ?? undefined}
        open={open}
        onClose={onClose}>
        <MenuItem onClick={() => closeRepresentations([representation])}>{t('close')}</MenuItem>
        <MenuItem
          disabled={representations.length <= 1}
          onClick={() => closeRepresentations(representations.filter((entry) => entry.id !== representation.id))}>
          {t('closeOthers')}
        </MenuItem>
        <MenuItem
          disabled={representations[representations.length - 1]?.id === representation.id}
          onClick={() => {
            const index = representations.findIndex((entry) => entry.id === representation.id);
            closeRepresentations(index === -1 ? [] : representations.slice(index + 1));
          }}>
          {t('closeTabsAfter')}
        </MenuItem>
        <MenuItem onClick={() => closeRepresentations(representations)}>{t('closeAll')}</MenuItem>
      </Menu>
    </>
  );
};
