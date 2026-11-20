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

export { DiagramContext } from './contexts/DiagramContext';
export type { DiagramContextValue } from './contexts/DiagramContext.types';
export { NodeTypeContext } from './contexts/NodeContext';
export type { NodeTypeContextValue, NodeTypeContributionElement } from './contexts/NodeContext.types';
export { convertBorderNodePosition } from './converter/convertBorderNodes';
export { convertLineStyle, isListLayoutStrategy } from './converter/convertDiagram';
export { AlignmentMap } from './converter/convertDiagram.types';
export type { IConvertEngine, INodeConverter } from './converter/ConvertEngine.types';
export { convertHandles } from './converter/convertHandles';
export { convertInsideLabel, convertLabelStyle, convertOutsideLabels } from './converter/convertLabel';
export { diagramDialogContributionExtensionPoint } from './dialog/DialogContextExtensionPoints';
export type {
  DiagramDialogComponentProps,
  DiagramDialogContribution,
  DiagramDialogVariable,
} from './dialog/DialogContextExtensionPoints.types';
export { useDialog } from './dialog/useDialog';
export type { UseDialogValue } from './dialog/useDialog.types';
export type { GQLNodeDescription } from './graphql/query/nodeDescriptionFragment.types';
export type { GQLDiagram, GQLHandleLayoutData, GQLNodeLayoutData } from './graphql/subscription/diagramFragment.types';
export type { GQLEdge } from './graphql/subscription/edgeFragment.types';
export { GQLViewModifier } from './graphql/subscription/nodeFragment.types';
export type { GQLNode, GQLNodeDecorator, GQLNodeStyle } from './graphql/subscription/nodeFragment.types';
export { Action, ACTION_ICON_SIZE } from './renderer/actions/Action';
export type { ActionProps } from './renderer/actions/Action.types';
export { ActionsContainer } from './renderer/actions/ActionsContainer';
export type { ActionsContainerProps } from './renderer/actions/ActionsContainer.types';
export { diagramNodeActionOverrideContributionExtensionPoint } from './renderer/actions/DiagramNodeActionExtensionPoints';
export type { DiagramNodeActionOverrideContribution } from './renderer/actions/DiagramNodeActionExtensionPoints.types';
export { useActions } from './renderer/actions/useActions';
export { ManageVisibilityContext } from './renderer/actions/visibility/ManageVisibilityContextProvider';
export type { ManageVisibilityContextValue } from './renderer/actions/visibility/ManageVisibilityContextProvider.types';
export { useConnectionLineNodeStyle } from './renderer/connector/useConnectionLineNodeStyle';
export { useConnectorNodeStyle } from './renderer/connector/useConnectorNodeStyle';
export { DecoratorContainer } from './renderer/decorators/DecoratorContainer';
export type { DecoratorContainerProps } from './renderer/decorators/DecoratorContainer.types';
export { BorderNodePosition as BorderNodePosition } from './renderer/DiagramRenderer.types';
export type {
  Diagram,
  EdgeData,
  NodeBorderWidths,
  NodeData,
  ReactFlowPropsCustomizer,
} from './renderer/DiagramRenderer.types';
export { diagramRendererReactFlowPropsCustomizerExtensionPoint } from './renderer/DiagramRendererExtensionPoints';
export { DiagramDirectEditInput } from './renderer/direct-edit/DiagramDirectEditInput';
export type { DiagramDirectEditInputProps } from './renderer/direct-edit/DiagramDirectEditInput.types';
export { useDiagramDirectEdit } from './renderer/direct-edit/useDiagramDirectEdit';
export { useDrop } from './renderer/drop/useDrop';
export { useDropNodes } from './renderer/dropNode/useDropNodes';
export { useDropNodeStyle } from './renderer/dropNode/useDropNodeStyle';
export { ConnectionCreationHandles } from './renderer/handles/ConnectionCreationHandles';
export { ConnectionHandles } from './renderer/handles/ConnectionHandles';
export type { ConnectionHandle } from './renderer/handles/ConnectionHandles.types';
export { ConnectionTargetHandle } from './renderer/handles/ConnectionTargetHandle';
export { useRefreshConnectionHandles } from './renderer/handles/useRefreshConnectionHandles';
export { Label } from './renderer/Label';
export { useArrangeAll } from './renderer/layout/arrange-all/useArrangeAll';
export type { UseArrangeAllValue } from './renderer/layout/arrange-all/useArrangeAll.types';
export { useLayoutConfigurations } from './renderer/layout/arrange-all/useLayoutConfigurations';
export type {
  GQLLayoutConfiguration,
  UseLayoutConfigurationsValue,
} from './renderer/layout/arrange-all/useLayoutConfigurations.types';
export { computePreviousPosition, computePreviousSize } from './renderer/layout/bounds';
export { useElkLayout } from './renderer/layout/elk/useElkLayout';
export type { UseElkLayoutValue } from './renderer/layout/elk/useElkLayout.types';
export { getNodeBorderWidth, getNodeBorderWidths } from './renderer/layout/getNodeBorderWidth';
export type { ForcedDimensions, LabelSize, RawDiagram } from './renderer/layout/layout.types';
export * from './renderer/layout/layoutBorderNodes';
export type { ILayoutEngine, INodeLayoutHandler } from './renderer/layout/LayoutEngine.types';
export * from './renderer/layout/layoutNode';
export { defaultHeight, defaultWidth } from './renderer/layout/layoutParams';
export { computeNodeHeight, computeNodeWidth } from './renderer/layout/nodeDimensions';
export { updateInsideLabelSize } from './renderer/layout/updateInsideLabelSize';
export { useLayout } from './renderer/layout/useLayout';
export { useSynchronizeLayoutData } from './renderer/layout/useSynchronizeLayoutData';
export { getNodeInnerBorderRadius } from './renderer/node/getNodeInnerBorderRadius';
export type { BorderRadius } from './renderer/node/getNodeInnerBorderRadius.types';
export { NodeContext } from './renderer/node/NodeContext';
export type { NodeContextValue } from './renderer/node/NodeContext.types';
export { NodeInsideLabel } from './renderer/node/NodeInsideLabel';
export type { NodeInsideLabelProps } from './renderer/node/NodeInsideLabel.types';
export { NodeTypeContribution } from './renderer/node/NodeTypeContribution';
export type { DiagramNodeType } from './renderer/node/NodeTypes.types';
export { Resizer } from './renderer/node/Resizer';
export { EdgeAppearanceSection } from './renderer/palette/appearance/edge/EdgeAppearanceSection';
export type {
  PaletteAppearanceSectionContributionComponentProps,
  PaletteAppearanceSectionContributionProps,
} from './renderer/palette/appearance/extensions/PaletteAppearanceSectionContribution.types';
export { paletteAppearanceSectionExtensionPoint } from './renderer/palette/appearance/extensions/PaletteAppearanceSectionExtensionPoints';
export { ImageNodeAppearanceSection } from './renderer/palette/appearance/ImageNodeAppearanceSection';
export { LabelAppearancePart } from './renderer/palette/appearance/label/LabelAppearancePart';
export { RectangularNodeAppearanceSection } from './renderer/palette/appearance/RectangularNodeAppearanceSection';
export { useResetNodeAppearance } from './renderer/palette/appearance/useResetNodeAppearance';
export { AppearanceColorPicker } from './renderer/palette/appearance/widget/AppearanceColorPicker';
export { AppearanceNumberTextfield } from './renderer/palette/appearance/widget/AppearanceNumberTextfield ';
export { AppearanceSelect } from './renderer/palette/appearance/widget/AppearanceSelect';
export { DIAGRAM_REPRESENTATION_KIND } from './renderer/palette/DiagramPalette';
export type { DiagramToolbarActionProps } from './renderer/toolbar/DiagramToolbar.types';
export { diagramToolbarActionExtensionPoint } from './renderer/toolbar/DiagramToolbarExtensionPoints';
export type { IElementSVGExportHandler } from './renderer/toolbar/experimental-svg-export/SVGExportEngine.types';
export { svgExportIElementSVGExportHandlerExtensionPoint } from './renderer/toolbar/experimental-svg-export/SVGExportHandlerExtensionPoints';
export type { GQLToolVariable, GQLToolVariableType } from './renderer/tools/useInvokePaletteTool.types';
export { DiagramRepresentation } from './representation/DiagramRepresentation';
export type { GQLDiagramDescription } from './representation/DiagramRepresentation.types';
