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
import AccountTreeIcon from '@mui/icons-material/AccountTree';
import SearchIcon from '@mui/icons-material/Search';
import { Meta, StoryObj } from '@storybook/react-vite';
import { Omnibox } from './Omnibox';
import { OmniboxCommand } from './Omnibox.types';

const commands: OmniboxCommand[] = [
  {
    id: 'open-model',
    label: 'Open a model',
    icon: <AccountTreeIcon />,
    description: 'Open an existing model',
  },
  {
    id: 'search',
    label: 'Search for an element',
    icon: <SearchIcon />,
    description: 'Switch to element search mode',
  },
];

const meta: Meta<typeof Omnibox> = {
  title: 'Core/Omnibox',
  component: Omnibox,
  parameters: {
    layout: 'fullscreen',
  },
  args: {
    open: true,
    loading: false,
    commands,
    onQuery: () => undefined,
    onCommandClick: () => undefined,
    onClose: () => undefined,
  },
};

export default meta;

type Story = StoryObj<typeof meta>;

export const WithCommands: Story = {};

export const Loading: Story = {
  args: {
    loading: true,
    commands: null,
  },
};

export const NoResults: Story = {
  args: {
    commands: [],
  },
};
