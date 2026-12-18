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
import { TabProps } from '@mui/material/Tab';
import { RepresentationMetadata } from './Workbench.types';

export interface RepresentationNavigationTabProps extends TabProps {
  representation: RepresentationMetadata;
  representations: RepresentationMetadata[];
  onCloseRepresentations: (representations: RepresentationMetadata[]) => void;
}

export interface RepresentationNavigationTabState {
  anchor: HTMLElement | null;
  position: { top: number; left: number } | null;
}
