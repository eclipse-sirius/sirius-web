/*******************************************************************************
 * Copyright (c) 2022, 2026 Obeo.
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
import { useMutation } from '@apollo/client';
import { getCSSColor, useData, useMultiToast, useSelection } from '@eclipse-sirius/sirius-components-core';
import { GQLWidget, widgetContributionExtensionPoint } from '@eclipse-sirius/sirius-components-forms';
import HelpOutlineOutlined from '@mui/icons-material/HelpOutlineOutlined';
import Typography from '@mui/material/Typography';
import React, { useEffect, useRef, useState } from 'react';
import { makeStyles } from 'tss-react/mui';
import { FlexboxContainerWidgetState, FlexboxContainerWidgetStyleProps } from './FlexboxContainerWidget.types';
import { addWidgetMutation, moveWidgetMutation } from './FormDescriptionEditorEventFragment';
import {
  GQLAddWidgetInput,
  GQLAddWidgetMutationData,
  GQLAddWidgetMutationVariables,
  GQLAddWidgetPayload,
  GQLErrorPayload,
  GQLMoveWidgetInput,
  GQLMoveWidgetMutationData,
  GQLMoveWidgetMutationVariables,
  GQLMoveWidgetPayload,
} from './FormDescriptionEditorEventFragment.types';
import { WidgetEntry } from './WidgetEntry';
import { FlexboxContainerWidgetProps } from './WidgetEntry.types';
import { isKind } from './WidgetOperations';
import { useFormDescriptionEditor } from './hooks/useFormDescriptionEditor';

const isErrorPayload = (payload: GQLAddWidgetPayload | GQLMoveWidgetPayload): payload is GQLErrorPayload =>
  payload.__typename === 'ErrorPayload';

const useStyles = makeStyles<FlexboxContainerWidgetStyleProps>()((theme, props) => ({
  selected: {
    color: theme.palette.primary.main,
  },
  containerAndLabel: {
    margin: props.margin ?? (props.hasBorderStyle ? theme.spacing(0.5) : 0),
    padding: props.padding ?? (props.hasBorderStyle ? theme.spacing(0.5) : 0),
    borderWidth: props.borderSize,
    borderColor: props.borderColor ? getCSSColor(props.borderColor, theme) : 'gray',
    borderStyle: props.borderLineStyle,
    borderRadius: props.borderRadius,
    outline: 'none',
  },
  container: {
    display: 'flex',
    flexWrap: props.flexWrap,
    flexDirection: props.flexDirection,
    gap: props.gap ?? undefined,
    alignItems: props.alignItems,
    justifyContent: props.justifyContent,
    '& > *': {
      marginBottom: theme.spacing(0),
    },
    paddingLeft: props.padding === null ? theme.spacing(1) : 0,
  },
  bottomDropArea: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: 'whitesmoke',
    borderRadius: '10px',
    color: 'gray',
    height: '30px',
    width: '100%',
  },
  dragOver: {
    borderWidth: '1px',
    borderStyle: 'dashed',
    borderColor: theme.palette.primary.main,
  },
  propertySectionLabel: {
    display: 'flex',
    flexDirection: 'row',
    alignItems: 'center',
  },
}));

export const FlexboxContainerWidget = ({ page, widget }: FlexboxContainerWidgetProps) => {
  const { editingContextId, representationId, readOnly } = useFormDescriptionEditor();
  const noop = () => {};
  const { classes } = useStyles({
    flexDirection: widget.flexDirection,
    flexWrap: widget.flexWrap,
    hasBorderStyle: !!widget.borderStyle,
    borderSize: widget.borderStyle?.size || 1,
    borderColor: widget.borderStyle?.color ?? null,
    borderLineStyle: widget.borderStyle?.lineStyle || 'solid',
    borderRadius: widget.borderStyle?.radius ?? 0,
    justifyContent: widget.justifyContent,
    alignItems: widget.alignItems,
    margin: widget.margin,
    padding: widget.padding,
    gap: widget.gap,
  });

  const initialState: FlexboxContainerWidgetState = { selected: false };
  const [state, setState] = useState<FlexboxContainerWidgetState>(initialState);
  const { selected } = state;
  const { selection } = useSelection();
  const { addErrorMessage, addMessages } = useMultiToast();

  const [addWidget, { loading: addWidgetLoading, data: addWidgetData, error: addWidgetError }] = useMutation<
    GQLAddWidgetMutationData,
    GQLAddWidgetMutationVariables
  >(addWidgetMutation);

  useEffect(() => {
    if (!addWidgetLoading) {
      if (addWidgetError) {
        addErrorMessage(addWidgetError.message);
      }
      if (addWidgetData) {
        const { addWidget } = addWidgetData;
        if (isErrorPayload(addWidget)) {
          addMessages(addWidget.messages);
        }
      }
    }
  }, [addWidgetLoading, addWidgetData, addWidgetError]);

  const ref = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (ref.current && selection.entries.find((entry) => entry.id === widget.id)) {
      ref.current.focus();
      setState((prevState) => {
        return { ...prevState, selected: true };
      });
    } else {
      setState((prevState) => {
        return { ...prevState, selected: false };
      });
    }
  }, [selection, widget]);

  const [moveWidget, { loading: moveWidgetLoading, data: moveWidgetData, error: moveWidgetError }] = useMutation<
    GQLMoveWidgetMutationData,
    GQLMoveWidgetMutationVariables
  >(moveWidgetMutation);

  useEffect(() => {
    if (!moveWidgetLoading) {
      if (moveWidgetError) {
        addErrorMessage(moveWidgetError.message);
      }
      if (moveWidgetData) {
        const { moveWidget } = moveWidgetData;
        if (isErrorPayload(moveWidget)) {
          addMessages(moveWidget.messages);
        }
      }
    }
  }, [moveWidgetLoading, moveWidgetData, moveWidgetError]);

  const handleDragEnter: React.DragEventHandler<HTMLDivElement> = (event) => {
    event.preventDefault();
    event.currentTarget.classList.add(classes.dragOver);
  };
  const handleDragOver: React.DragEventHandler<HTMLDivElement> = (event) => {
    event.preventDefault();
    event.currentTarget.classList.add(classes.dragOver);
  };
  const handleDragLeave: React.DragEventHandler<HTMLDivElement> = (event) => {
    event.preventDefault();
    event.currentTarget.classList.remove(classes.dragOver);
  };
  const { data: widgetContributions } = useData(widgetContributionExtensionPoint);
  const handleDrop: React.DragEventHandler<HTMLDivElement> = (event) => {
    event.preventDefault();
    event.currentTarget.classList.remove(classes.dragOver);

    const id: string = event.dataTransfer.getData('draggedElementId');
    const type: string = event.dataTransfer.getData('draggedElementType');
    if (type !== 'Widget') {
      return;
    }

    let index = widget.children?.length ?? 0;
    if (isKind(id) || widgetContributions.find((widgetContribution) => widgetContribution.name === id)) {
      const addWidgetInput: GQLAddWidgetInput = {
        id: crypto.randomUUID(),
        editingContextId,
        representationId,
        containerId: widget.id,
        kind: id,
        index,
      };
      const addWidgetVariables: GQLAddWidgetMutationVariables = { input: addWidgetInput };
      addWidget({ variables: addWidgetVariables });
    } else {
      if (widget.children && widget.children.find((w: GQLWidget) => w.id === id)) {
        index--;
      }
      const moveWidgetInput: GQLMoveWidgetInput = {
        id: crypto.randomUUID(),
        editingContextId,
        representationId,
        containerId: widget.id,
        widgetId: id,
        index,
      };
      const moveWidgetVariables: GQLMoveWidgetMutationVariables = { input: moveWidgetInput };
      moveWidget({ variables: moveWidgetVariables });
    }
  };

  let children = (widget.children ?? []).map((childWidget: GQLWidget) => {
    return (
      <WidgetEntry
        key={childWidget.id}
        page={page}
        container={widget}
        widget={childWidget}
        flexDirection={widget.flexDirection}
        flexGrow={widget.flexGrow}
      />
    );
  });

  return (
    <div className={classes.containerAndLabel} data-testid={`flexbox-${widget.label}`} tabIndex={0} ref={ref}>
      <div className={classes.propertySectionLabel}>
        <Typography
          variant="subtitle2"
          className={selected ? classes.selected : ''}
          onFocus={() =>
            setState((prevState) => {
              return { ...prevState, selected: true };
            })
          }
          onBlur={() =>
            setState((prevState) => {
              return { ...prevState, selected: false };
            })
          }>
          {widget.label}
        </Typography>
        {widget.hasHelpText ? <HelpOutlineOutlined color="secondary" style={{ marginLeft: 8, fontSize: 16 }} /> : null}
      </div>
      <div className={classes.container}>{children}</div>
      <div
        data-testid={`${widget.__typename}-Widgets-DropArea-${widget.id}`}
        className={classes.bottomDropArea}
        onDragEnter={readOnly ? noop : handleDragEnter}
        onDragOver={readOnly ? noop : handleDragOver}
        onDragLeave={readOnly ? noop : handleDragLeave}
        onDrop={readOnly ? noop : handleDrop}>
        <Typography variant="body1">{'Drag and drop a widget here'}</Typography>
      </div>
    </div>
  );
};
