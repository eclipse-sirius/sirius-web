/*******************************************************************************
 * Copyright (c) 2019, 2026 Obeo.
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
import Box from '@mui/material/Box';
import { NavigationBar } from '../../../navigationBar/NavigationBar';
import { useCurrentProject } from '../useCurrentProject';
import { EditProjectNavbarProps } from './EditProjectNavbar.types';
import { ProjectTitle } from './ProjectTitle';

export const EditProjectNavbar = ({ workbenchHandle }: EditProjectNavbarProps) => {
  const { project } = useCurrentProject();

  return (
    <NavigationBar>
      <Box
        sx={{
          display: 'grid',
          gridTemplateRows: '1fr',
          gridTemplateColumns: '1fr',
          alignItems: 'center',
        }}>
        <ProjectTitle name={project.name} workbenchHandle={workbenchHandle} key={project.id} />
      </Box>
    </NavigationBar>
  );
};
