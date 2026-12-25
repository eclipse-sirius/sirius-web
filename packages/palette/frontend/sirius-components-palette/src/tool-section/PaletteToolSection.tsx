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
import { DataExtension, useData } from '@eclipse-sirius/sirius-components-core';
import Box from '@mui/material/Box';
import Divider from '@mui/material/Divider';
import List from '@mui/material/List';
import Slide from '@mui/material/Slide';
import Typography from '@mui/material/Typography';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { makeStyles } from 'tss-react/mui';
import { PaletteToolContributionProps } from '../extensions/PaletteToolContribution.types';
import { paletteToolExtensionPoint } from '../extensions/PaletteToolExtensionPoints';
import { isPaletteDivider, isTool, isToolSection } from '../Palette';
import { GQLPaletteEntry, GQLToolSection } from '../Palette.types';
import { usePalette } from '../usePalette';
import { PaletteToolSectionProps, PaletteToolSectionStateValue } from './PaletteToolSection.types';
import { ToolSectionEntry } from './ToolSectionEntry';
import { ToolSectionHeader } from './ToolSectionHeader';
import { useTool } from './useTool';

const useStyle = makeStyles()(() => ({
  container: {
    display: 'grid',
    gridTemplateRows: `repeat(2,min-content) 1fr`,
    overflowY: 'auto',
    overflowX: 'hidden',
  },
  toolListContainer: {
    display: 'grid',
    overflowY: 'auto',
    overflowX: 'hidden',
    gridTemplateColumns: '100%',
  },
  toolList: {
    gridRowStart: 1,
    gridColumnStart: 1,
    width: '100%',
    padding: 0,
  },
}));

const defaultStateValue: PaletteToolSectionStateValue = {
  currentSectionId: undefined,
  history: [],
  direction: 'left',
};

const findToolsInToolSection = (section: GQLToolSection, currentSectionId: string | undefined) => {
  if (section.id === currentSectionId) {
    return section.tools;
  } else {
    return [];
  }
};

/**
 *
 * @technical-debt The extension contributed with the prop extensionSections section should be contributed using a dedicated extension point
 *
 */
export const PaletteToolSection = ({
  representationKind,
  representationElementIds,
  palette,
  lastToolInvokedId,
  onToolClick,
  onBackToMainList,
  onClose,
  extensionSections,
}: PaletteToolSectionProps) => {
  const [state, setState] = useState<PaletteToolSectionStateValue>(defaultStateValue);
  const { classes } = useStyle();

  const isFirstRender = useRef<boolean>(true);
  const { setLastToolInvokedId } = usePalette();
  const { getRenderedTool } = useTool();
  const { t } = useTranslation('sirius-components-palette', { keyPrefix: 'palette' });
  const paletteToolData: DataExtension<PaletteToolContributionProps[]> = useData(paletteToolExtensionPoint);

  useEffect(() => {
    isFirstRender.current = false;
  }, []);

  const navigateTo = (event: React.MouseEvent<HTMLDivElement, MouseEvent>, sectionId: string | undefined) => {
    event.stopPropagation();
    setState((prev) => ({
      currentSectionId: sectionId,
      history: [...prev.history, prev.currentSectionId],
      direction: 'left',
    }));
  };

  const navigateBack = () => {
    onBackToMainList();
    setState((prev) => {
      const history = [...prev.history];
      const currentSectionId = history.pop() ?? undefined;
      return { currentSectionId, history, direction: 'right' };
    });
  };

  let currentEntries: GQLPaletteEntry[] =
    state.currentSectionId === undefined
      ? palette.paletteEntries
      : palette.paletteEntries
          .filter(isToolSection)
          .flatMap((entry) => findToolsInToolSection(entry, state.currentSectionId));

  // Backend tools/tools section/dividers
  const listItemsRendered: React.JSX.Element[] = currentEntries.flatMap((paletteEntry: GQLPaletteEntry) => {
    if (isTool(paletteEntry)) {
      const renderedTool = getRenderedTool(
        palette,
        paletteEntry.id,
        representationElementIds,
        representationKind,
        false,
        false,
        null,
        onToolClick
      );
      return renderedTool ?? [];
    } else if (isToolSection(paletteEntry) && paletteEntry.tools.length > 0) {
      return (
        <ToolSectionEntry id={paletteEntry.id} label={paletteEntry.label} onNavigate={navigateTo}></ToolSectionEntry>
      );
    } else if (isPaletteDivider(paletteEntry)) {
      return <Divider key={'divider_' + paletteEntry.id} />;
    }
    return [];
  });

  // Tools contributions
  paletteToolData.data
    .filter((contributedTool) => contributedTool.canHandle(representationKind))
    .filter((contributedTool) => contributedTool.sectionId === state.currentSectionId)
    .forEach((contributedTool) => {
      const ContributedComponent = contributedTool.component;
      listItemsRendered.push(
        <ContributedComponent
          representationElementIds={representationElementIds}
          onInvoked={() => setLastToolInvokedId(palette.id, contributedTool.id)}
          asLastToolUsed={false}
          searchedValue={null}></ContributedComponent>
      );
    });

  //Extension section
  if (state.currentSectionId === undefined) {
    extensionSections.forEach((extensionSection) => {
      listItemsRendered.push(
        <ToolSectionEntry
          id={extensionSection.props.id}
          label={extensionSection.props.title}
          onNavigate={navigateTo}></ToolSectionEntry>
      );
    });
  } else {
    extensionSections
      .filter((extensionSection) => extensionSection.props.id === state.currentSectionId)
      .forEach((extensionSection) => {
        const SectionComponent = extensionSection.props.component;
        listItemsRendered.push(
          <div className={classes.toolList}>
            <SectionComponent
              onBackToMainList={navigateBack}
              diagramElementIds={representationElementIds}
              onClose={onClose}
            />
          </div>
        );
      });
  }

  const lastToolRendered: React.JSX.Element | null = getRenderedTool(
    palette,
    lastToolInvokedId,
    representationElementIds,
    representationKind,
    true,
    false,
    null,
    onToolClick
  );

  const lastUsedTool: React.JSX.Element = lastToolRendered ? (
    <>
      {lastToolRendered}
      <Divider />
    </>
  ) : (
    <></>
  );

  const containerRef = React.useRef<HTMLElement>(null);

  const currentSection: GQLToolSection | undefined = palette.paletteEntries
    .filter(isToolSection)
    .find((entry) => entry.id === state.currentSectionId);

  return (
    <Box className={classes.container}>
      {lastUsedTool}
      <Box className={classes.toolListContainer} ref={containerRef} data-testid={'palette-tool-section'}>
        <Slide
          key={state.currentSectionId ?? 'main'}
          direction={state.direction}
          in
          appear={!isFirstRender.current}
          container={containerRef.current}
          mountOnEnter
          unmountOnExit>
          <Box>
            <List className={classes.toolList} component="nav">
              {!!currentSection ? (
                <ToolSectionHeader title={currentSection.label} navigateBack={navigateBack}></ToolSectionHeader>
              ) : null}
              {listItemsRendered.length === 0 && !lastToolRendered && palette.quickAccessTools.length === 0 ? (
                <Typography component="li" variant="body2" color="text.secondary" sx={{ px: 2, py: 1 }}>
                  {t('noToolsAvailable')}
                </Typography>
              ) : (
                listItemsRendered
              )}
            </List>
          </Box>
        </Slide>
      </Box>
    </Box>
  );
};
