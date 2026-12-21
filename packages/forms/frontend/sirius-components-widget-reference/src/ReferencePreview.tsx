/*******************************************************************************
 * Copyright (c) 2023, 2026 Obeo.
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
import { IconOverlay, getCSSColor, useSelection } from '@eclipse-sirius/sirius-components-core';
import { GQLWidget, PreviewWidgetProps, getTextDecorationLineValue } from '@eclipse-sirius/sirius-components-forms';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import HelpOutlineOutlined from '@mui/icons-material/HelpOutlineOutlined';
import MoreHorizIcon from '@mui/icons-material/MoreHoriz';
import Autocomplete from '@mui/material/Autocomplete';
import Chip from '@mui/material/Chip';
import IconButton from '@mui/material/IconButton';
import InputAdornment from '@mui/material/InputAdornment';
import TextField from '@mui/material/TextField';
import Typography from '@mui/material/Typography';
import { useEffect, useRef, useState } from 'react';
import { makeStyles } from 'tss-react/mui';
import { GQLReferenceWidget, GQLReferenceWidgetStyle } from './ReferenceWidgetFragment.types';

const isReferenceWidget = (widget: GQLWidget): widget is GQLReferenceWidget => widget.__typename === 'ReferenceWidget';

const useStyles = makeStyles<GQLReferenceWidgetStyle>()(
  (theme, { color, fontSize, italic, bold, underline, strikeThrough }) => ({
    referenceValueStyle: {
      color: color ? getCSSColor(color, theme) : undefined,
      fontSize: fontSize ? fontSize : undefined,
      fontStyle: italic ? 'italic' : 'unset',
      fontWeight: bold ? 'bold' : 'unset',
      textDecorationLine: getTextDecorationLineValue(underline ?? null, strikeThrough ?? null),
    },
    selected: {
      color: theme.palette.primary.main,
    },
    propertySectionLabel: {
      display: 'flex',
      flexDirection: 'row',
      alignItems: 'center',
    },
    propertySection: {
      overflowX: 'hidden',
    },
  })
);

export const ReferencePreview = ({ widget }: PreviewWidgetProps) => {
  let style: GQLReferenceWidgetStyle | null = null;
  if (isReferenceWidget(widget)) {
    const referenceWidget: GQLReferenceWidget = widget;
    style = referenceWidget.style;
  }
  const props: GQLReferenceWidgetStyle = {
    color: style?.color ?? null,
    fontSize: style?.fontSize ?? null,
    italic: style?.italic ?? null,
    bold: style?.bold ?? null,
    underline: style?.underline ?? null,
    strikeThrough: style?.strikeThrough ?? null,
  };
  const { classes } = useStyles(props);

  const [selected, setSelected] = useState<boolean>(false);
  const { selection } = useSelection();
  const ref = useRef<HTMLInputElement | null>(null);

  useEffect(() => {
    if (ref.current && selection.entries.find((entry) => entry.id === widget.id)) {
      ref.current.focus();
      setSelected(true);
    } else {
      setSelected(false);
    }
  }, [selection, widget]);

  if (!isReferenceWidget(widget)) {
    return null;
  }

  const options = [{ label: 'Referenced Value', iconURL: '/api/images/icons/full/obj16/Entity.svg' }];
  return (
    <div className={classes.propertySection}>
      <div className={classes.propertySectionLabel}>
        <Typography variant="subtitle2" className={selected ? classes.selected : ''}>
          {widget.label}
        </Typography>
        {widget.hasHelpText ? <HelpOutlineOutlined color="secondary" style={{ marginLeft: 8, fontSize: 16 }} /> : null}
      </div>
      <Autocomplete
        data-testid={widget.label}
        multiple
        filterSelectedOptions
        disabled={false}
        readOnly={!widget.selectable}
        forcePopupIcon={widget.selectable}
        open={false}
        loading={false}
        options={options}
        value={options}
        disableClearable
        renderTags={(value, getTagProps) =>
          value.map(({ label, iconURL }, index) => {
            const { key, onDelete, ...tagProps } = getTagProps({ index });
            return (
              <Chip
                key={key}
                classes={{ label: classes.referenceValueStyle }}
                label={label}
                data-testid={`reference-value-${label}`}
                icon={
                  <div>
                    <IconOverlay iconURLs={[iconURL]} alt={''} />
                  </div>
                }
                {...tagProps}
                onDelete={widget.removable ? (onDelete ?? (() => {})) : undefined}
              />
            );
          })
        }
        renderInput={(params) => (
          <TextField
            inputRef={ref}
            {...params}
            variant="standard"
            error={widget.diagnostics.length > 0}
            helperText={widget.diagnostics[0]?.message}
            InputProps={{
              readOnly: true,
              ...params.InputProps,
              endAdornment: (
                <>
                  {params.InputProps.endAdornment}
                  <InputAdornment position="end">
                    {widget.selectable ? (
                      <IconButton
                        aria-label="edit"
                        size="small"
                        title="Edit"
                        disabled={false}
                        data-testid={`${widget.label}-more`}>
                        <MoreHorizIcon />
                      </IconButton>
                    ) : null}
                    {widget.createButton ? (
                      <IconButton
                        aria-label="add"
                        size="small"
                        title="Create an object"
                        disabled={false}
                        data-testid={`${widget.label}-add`}>
                        <AddIcon />
                      </IconButton>
                    ) : null}
                    {widget.clearButton ? (
                      <IconButton
                        aria-label="clear"
                        size="small"
                        title="Clear"
                        disabled={false}
                        data-testid={`${widget.label}-clear`}>
                        <DeleteIcon />
                      </IconButton>
                    ) : null}
                  </InputAdornment>
                </>
              ),
            }}
          />
        )}
      />
    </div>
  );
};
