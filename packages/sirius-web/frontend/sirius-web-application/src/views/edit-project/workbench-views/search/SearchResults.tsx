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
import { IconOverlay, useSelection, useSelectionTargets } from '@eclipse-sirius/sirius-components-core';
import YoutubeSearchedForIcon from '@mui/icons-material/YoutubeSearchedFor';
import CircularProgress from '@mui/material/CircularProgress';
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListItemText from '@mui/material/ListItemText';
import { SxProps, Theme } from '@mui/material/styles';
import Typography from '@mui/material/Typography';
import { useEffect, useState } from 'react';
import { List as FixedSizeList, type RowComponentProps } from 'react-window';
import { makeStyles } from 'tss-react/mui';
import { SearchResultProps } from './SearchResult.types';
import { GQLObject } from './useSearch.types';
import { useTranslation } from 'react-i18next';

const useSearchResultStyles = makeStyles()((theme) => ({
  results: {
    display: 'grid',
    gridTemplateRows: 'min-content minmax(0, 1fr)', // status, matches
    gridTemplateColumns: 'minmax(0, 1fr)',
    overflow: 'hidden',
  },
  statusMessage: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    gap: '10px',
    padding: '10px',
  },
  matches: {
    display: 'grid',
    gridTemplateRows: 'minmax(0, 1fr)',
    gridTemplateColumns: 'minmax(0, 1fr)',
    overflow: 'auto',
  },
  matchItem: {
    cursor: 'pointer',
    '&:hover': {
      backgroundColor: theme.palette.action.hover,
    },
  },
}));

const useSecondsSince = (startTime: number, refreshDelay: number = 1000): number => {
  const [secondsSince, setSecondsSince] = useState<number>(0);

  useEffect(() => {
    if (startTime) {
      const timeout = setInterval(() => {
        setSecondsSince(Math.floor((Date.now() - startTime) / 1000));
      }, refreshDelay);
      return () => clearInterval(timeout);
    } else {
      return undefined;
    }
  }, [startTime, refreshDelay]);

  return secondsSince;
};

const AgeIndicator = ({ timestamp }: { timestamp: number }) => {
  const { t } = useTranslation('sirius-web-application', { keyPrefix: 'ageIndicator' });
  const resultsAge = useSecondsSince(timestamp, 60_000);
  const resultsAgeText =
    resultsAge < 60
      ? t('lessThanAMinute')
      : resultsAge < 3_600
        ? t('minutes', { minutes: Math.floor(resultsAge / 60) })
        : resultsAge < 86_400
          ? t('hours', { hours: Math.floor(resultsAge / 3_600) })
          : t('days', { days: Math.floor(resultsAge / 86_400) });
  return (
    <Typography variant="caption" color="secondary">
      {t('performedAgo', { age: resultsAgeText })}
    </Typography>
  );
};

export const SearchResults = ({ loading, query, result, timestamp }: SearchResultProps) => {
  const { classes } = useSearchResultStyles();
  const { t } = useTranslation('sirius-web-application', { keyPrefix: 'searchResults' });
  const matches = result?.matches || [];

  let status: React.JSX.Element;
  if (loading) {
    status = (
      <>
        <CircularProgress size="16px" data-testid="search-in-progress" color="secondary" />
        <Typography variant="subtitle2" color="secondary">
          {t('searchInProgress')}
        </Typography>
      </>
    );
  } else if (result === null) {
    status = (
      <Typography variant="subtitle2" color="secondary">
        {t('noSearchLaunchedYet')}
      </Typography>
    );
  } else {
    status = (
      <>
        <YoutubeSearchedForIcon color="secondary" />
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'start' }}>
          <Typography variant="subtitle2" color="secondary">
            {t('resultsFor', { count: matches.length, query: query.text })}
          </Typography>
          <AgeIndicator timestamp={timestamp} />
        </div>
      </>
    );
  }

  return (
    <div className={classes.results} data-role="result">
      <div className={classes.statusMessage}>{status}</div>
      <List dense disablePadding className={classes.matches} data-testid="search-matches">
        {matches.length > 0 ? (
          <FixedSizeList rowComponent={MatchRow} rowProps={{ matches }} rowCount={matches.length} rowHeight={34} />
        ) : null}
      </List>
    </div>
  );
};

const MatchRow = ({ matches, index, style }: RowComponentProps<{ matches: GQLObject[] }>) => {
  const { setSelection } = useSelection();
  const { selectionTargets } = useSelectionTargets();
  const { t } = useTranslation('sirius-web-application', { keyPrefix: 'matchRow' });
  const onMatchSelected = (match: GQLObject) => {
    const newSelection = { entries: [{ id: match.id }] };
    setSelection(newSelection);
    selectionTargets.forEach((target) => {
      if (target.applySelection) {
        target.applySelection(newSelection);
      }
    });
  };

  const matchItemStyle: SxProps<Theme> = (theme) => ({
    cursor: 'pointer',
    '&:hover': {
      backgroundColor: theme.palette.action.hover,
    },
  });

  const matchedObject = matches[index];
  return (
    <ListItem key={index} style={style} sx={matchItemStyle} onClick={() => onMatchSelected(matchedObject)}>
      <ListItemIcon sx={{ minWidth: '24px' }}>
        <IconOverlay iconURLs={matchedObject.iconURLs} alt={t('iconOverlayAlt')} />
      </ListItemIcon>
      <ListItemText
        primary={matchedObject.label}
        sx={{
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          whiteSpace: 'nowrap',
          maxWidth: '100ch',
        }}
      />
    </ListItem>
  );
};
