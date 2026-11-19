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
import { getCSSColor } from '@eclipse-sirius/sirius-components-core';
import { makeStyles } from 'tss-react/mui';
import {
  FlexboxContainerPropertySectionProps,
  FlexboxContainerPropertySectionStyleProps,
} from './FlexboxContainerPropertySection.types';
import { PropertySection } from './PropertySection';
import { PropertySectionLabel } from './PropertySectionLabel';

const useFlexboxContainerPropertySectionStyles = makeStyles<FlexboxContainerPropertySectionStyleProps>()(
  (theme, props) => ({
    containerAndLabel: {
      margin: props.margin ?? (props.hasBorderStyle ? theme.spacing(0.5) : 0),
      padding: props.padding ?? (props.hasBorderStyle ? theme.spacing(0.5) : 0),
      borderWidth: props.borderSize,
      borderColor: props.borderColor ? getCSSColor(props.borderColor, theme) : 'transparent',
      borderStyle: props.borderLineStyle,
      borderRadius: props.borderRadius,
    },
    container: {
      display: 'flex',
      flexWrap: props.flexWrap,
      flexDirection: props.flexDirection,
      justifyContent: props.justifyContent,
      alignItems: props.alignItems,
      gap: props.gap ?? undefined,
      '& > *': {
        marginBottom: theme.spacing(0),
      },
    },
    children: {
      flexGrow: props.flexGrow,
    },
  })
);

export const FlexboxContainerPropertySection = ({
  editingContextId,
  formId,
  widget,
  readOnly,
}: FlexboxContainerPropertySectionProps) => {
  const { classes } = useFlexboxContainerPropertySectionStyles({
    flexDirection: widget.flexDirection,
    flexWrap: widget.flexWrap,
    flexGrow: widget.flexGrow,
    hasBorderStyle: !!widget.borderStyle,
    borderSize: widget.borderStyle?.size ?? 0,
    borderColor: widget.borderStyle?.color ?? null,
    borderLineStyle: widget.borderStyle?.lineStyle || 'solid',
    borderRadius: widget.borderStyle?.radius ?? 0,
    justifyContent: widget.justifyContent,
    alignItems: widget.alignItems,
    margin: widget.margin,
    padding: widget.padding,
    gap: widget.gap,
  });

  let children = widget.children.map((childWidget) => (
    <div className={classes.children} key={childWidget.id}>
      <PropertySection
        editingContextId={editingContextId}
        formId={formId}
        widget={childWidget}
        readOnly={readOnly || widget.readOnly}
        key={childWidget.id}
      />
    </div>
  ));

  return (
    <div className={classes.containerAndLabel} data-testid={`flexbox-${widget.label}`}>
      <PropertySectionLabel editingContextId={editingContextId} formId={formId} widget={widget} />
      <div className={classes.container}>{children}</div>
    </div>
  );
};
