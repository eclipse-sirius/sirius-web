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
import { KeyboardEvent, MouseEvent, useState } from 'react';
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
  const open = state.anchor !== null;

  const index = representations.findIndex((entry) => entry.id === representation.id);
  const representationsBefore = index === -1 ? [] : representations.slice(0, index);
  const representationsAfter = index === -1 ? [] : representations.slice(index + 1);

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

  // Firefox still dispatches a contextmenu event after Shift+F10 even if the default behavior of the keydown event has been
  // prevented. The focus is then already in the menu, so the native menu would be displayed on top of it.
  const onMenuContextMenu = (event: MouseEvent<HTMLElement>): void => {
    event.preventDefault();
    event.stopPropagation();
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
        aria-keyshortcuts="Shift+F10 ContextMenu"
        aria-expanded={open ? true : undefined}
      />
      <Menu
        slotProps={{ list: { 'aria-labelledby': tabProps.id } }}
        anchorEl={state.anchor}
        anchorReference={state.position ? 'anchorPosition' : 'anchorEl'}
        anchorPosition={state.position ?? undefined}
        open={open}
        onContextMenu={onMenuContextMenu}
        onClose={onClose}>
        <MenuItem onClick={() => closeRepresentations([representation])}>{t('close')}</MenuItem>
        <MenuItem
          disabled={representations.length <= 1}
          onClick={() => closeRepresentations(representations.filter((entry) => entry.id !== representation.id))}>
          {t('closeOthers')}
        </MenuItem>
        <MenuItem
          disabled={representationsBefore.length === 0}
          onClick={() => closeRepresentations(representationsBefore)}>
          {t('closeTabsBefore')}
        </MenuItem>
        <MenuItem
          disabled={representationsAfter.length === 0}
          onClick={() => closeRepresentations(representationsAfter)}>
          {t('closeTabsAfter')}
        </MenuItem>
        <MenuItem onClick={() => closeRepresentations(representations)}>{t('closeAll')}</MenuItem>
      </Menu>
    </>
  );
};
