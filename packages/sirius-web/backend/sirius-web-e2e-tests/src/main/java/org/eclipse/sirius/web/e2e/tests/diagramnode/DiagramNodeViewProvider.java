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

package org.eclipse.sirius.web.e2e.tests.diagramnode;

import java.util.List;
import java.util.UUID;

import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.emf.ResourceMetadataAdapter;
import org.eclipse.sirius.components.emf.services.IDAdapter;
import org.eclipse.sirius.components.emf.services.JSONResourceFactory;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.ArrangeLayoutDirection;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.DiagramLayoutOption;
import org.eclipse.sirius.components.view.diagram.HeaderSeparatorDisplayMode;
import org.eclipse.sirius.components.view.diagram.InsideLabelDescription;
import org.eclipse.sirius.components.view.diagram.InsideLabelPosition;
import org.eclipse.sirius.components.view.diagram.LabelTextAlign;
import org.eclipse.sirius.components.view.diagram.LayoutStrategyDescription;
import org.eclipse.sirius.components.view.diagram.LineStyle;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.diagram.UserResizableDirection;
import org.eclipse.sirius.emfjson.resource.JsonResource;
import org.eclipse.sirius.web.e2e.tests.services.SiriusWebE2EColorPaletteBuilderProvider;
import org.eclipse.sirius.web.e2e.tests.services.SiriusWebE2EColorProvider;
import org.eclipse.sirius.web.e2e.tests.services.api.IE2EViewProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * The view provider for the simple node test suite.
 *
 * @author frouene
 */
@Profile("e2e")
@Service
@SuppressWarnings("checkstyle:MultipleStringLiterals")
public class DiagramNodeViewProvider implements IE2EViewProvider {

    @Override
    public List<View> createViews() {
        var colorPalette = new SiriusWebE2EColorPaletteBuilderProvider().getColorPaletteBuilder().build();
        IColorProvider colorProvider = new SiriusWebE2EColorProvider(List.of(colorPalette));

        var diagramDescription = this.createDiagramDescription(colorProvider);

        var view = new ViewBuilders().newView()
                .colorPalettes(colorPalette)
                .descriptions(
                        diagramDescription,
                        this.createHeaderBackgroundDiagramDescription(colorProvider)
                )
                .build();

        view.eAllContents().forEachRemaining(eObject -> eObject.eAdapters().add(new IDAdapter(UUID.nameUUIDFromBytes(EcoreUtil.getURI(eObject).toString().getBytes()))));

        String resourcePath = UUID.nameUUIDFromBytes("diagramNodeView".getBytes()).toString();
        JsonResource resource = new JSONResourceFactory().createResourceFromPath(resourcePath);
        resource.eAdapters().add(new ResourceMetadataAdapter("diagramNodeView"));
        resource.getContents().add(view);

        return List.of(view);
    }

    private DiagramDescription createDiagramDescription(IColorProvider colorProvider) {
        var toolbar = new DiagramBuilders().newDiagramToolbar()
                .expandedByDefault(false)
                .build();

        var iconLabelNodeDescription = this.getIconLabelNodeDescription(colorProvider);

        return new DiagramBuilders()
                .newDiagramDescription()
                .name(DiagramNodeDomainProvider.DOMAIN_NAME + " - node")
                .domainType(DiagramNodeDomainProvider.DOMAIN_NAME + "::Root")
                .titleExpression(DiagramNodeDomainProvider.DOMAIN_NAME + " diagram")
                .layoutOption(DiagramLayoutOption.NONE)
                .arrangeLayoutDirection(ArrangeLayoutDirection.UNDEFINED)
                .nodeDescriptions(this.getRectangularNodeDescription(colorProvider, iconLabelNodeDescription), iconLabelNodeDescription)
                .toolbar(toolbar)
                .style(new DiagramBuilders().newDiagramStyleDescription().build())
                .build();
    }

    private DiagramDescription createHeaderBackgroundDiagramDescription(IColorProvider colorProvider) {
        return new DiagramBuilders().newDiagramDescription()
                .name(DiagramNodeDomainProvider.DOMAIN_NAME + " - header background")
                .domainType(DiagramNodeDomainProvider.DOMAIN_NAME + "::Root")
                .titleExpression("Header background")
                .layoutOption(DiagramLayoutOption.NONE)
                .arrangeLayoutDirection(ArrangeLayoutDirection.UNDEFINED)
                .nodeDescriptions(
                        this.getHeaderBackgroundNodeDescription(colorProvider, "FreeForm", new DiagramBuilders().newFreeFormLayoutStrategyDescription().build()),
                        this.getHeaderBackgroundNodeDescription(colorProvider, "List", new DiagramBuilders().newListLayoutStrategyDescription().build()))
                .toolbar(new DiagramBuilders().newDiagramToolbar().expandedByDefault(false).build())
                .style(new DiagramBuilders().newDiagramStyleDescription().build())
                .build();
    }

    private NodeDescription getHeaderBackgroundNodeDescription(IColorProvider colorProvider, String layoutName, LayoutStrategyDescription layoutStrategy) {
        return new DiagramBuilders().newNodeDescription()
                .name(layoutName + "Header")
                .domainType(DiagramNodeDomainProvider.DOMAIN_NAME + "::Entity1")
                .semanticCandidatesExpression("aql:self.eContents()")
                .synchronizationPolicy(SynchronizationPolicy.SYNCHRONIZED)
                .collapsible(false)
                .userResizable(UserResizableDirection.BOTH)
                .keepAspectRatio(false)
                .defaultWidthExpression("160")
                .defaultHeightExpression("0")
                .style(new DiagramBuilders().newRectangularNodeStyleDescription()
                        .background(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_BLUE))
                        .borderColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_DARK))
                        .borderRadius(12)
                        .borderSize(1)
                        .borderLineStyle(LineStyle.SOLID)
                        .childrenLayoutStrategy(layoutStrategy)
                        .build())
                .insideLabel(this.getHeaderBackgroundLabel(colorProvider, layoutName))
                .build();
    }

    private InsideLabelDescription getHeaderBackgroundLabel(IColorProvider colorProvider, String layoutName) {
        return new DiagramBuilders().newInsideLabelDescription()
                .labelExpression(layoutName + " header")
                .textAlign(LabelTextAlign.LEFT)
                .position(InsideLabelPosition.TOP_CENTER)
                .style(new DiagramBuilders().newInsideLabelStyle()
                        .fontSize(14)
                        .italic(false)
                        .bold(false)
                        .underline(false)
                        .strikeThrough(false)
                        .borderColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_DARK))
                        .borderRadius(0)
                        .borderSize(0)
                        .borderLineStyle(LineStyle.SOLID)
                        .labelColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_DARK))
                        .background(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_RED))
                        .withHeader(true)
                        .headerSeparatorDisplayMode(HeaderSeparatorDisplayMode.NEVER)
                        .build())
                .build();
    }


    private NodeDescription getRectangularNodeDescription(IColorProvider colorProvider, NodeDescription iconLabelNodeDescription) {
        return new DiagramBuilders()
                .newNodeDescription()
                .name("RectangularNodeStyle")
                .domainType(DiagramNodeDomainProvider.DOMAIN_NAME + "::Entity1")
                .semanticCandidatesExpression("aql:self.eContents()")
                .synchronizationPolicy(SynchronizationPolicy.SYNCHRONIZED)
                .collapsible(true)
                .userResizable(UserResizableDirection.BOTH)
                .keepAspectRatio(false)
                .defaultWidthExpression("400")
                .defaultHeightExpression("400")
                .reusedChildNodeDescriptions(iconLabelNodeDescription)
                .style(
                        new DiagramBuilders()
                                .newRectangularNodeStyleDescription()
                                .background(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_BLUE))
                                .borderColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.BORDER_BLUE))
                                .borderRadius(3)
                                .borderSize(1)
                                .borderLineStyle(LineStyle.SOLID)
                                .childrenLayoutStrategy(new DiagramBuilders().newFreeFormLayoutStrategyDescription()
                                        .build())
                                .build()
                )
                .insideLabel(this.getInsideLabel(colorProvider))
                .build();
    }

    private NodeDescription getIconLabelNodeDescription(IColorProvider colorProvider) {
        return new DiagramBuilders()
                .newNodeDescription()
                .name("IconLabelNodeStyle")
                .domainType(DiagramNodeDomainProvider.DOMAIN_NAME + "::Entity1")
                .semanticCandidatesExpression("aql:self.eContents()")
                .synchronizationPolicy(SynchronizationPolicy.SYNCHRONIZED)
                .collapsible(true)
                .userResizable(UserResizableDirection.BOTH)
                .keepAspectRatio(false)
                .style(
                        new DiagramBuilders()
                                .newIconLabelNodeStyleDescription()
                                .background(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_BLUE))
                                .borderColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.BORDER_BLUE))
                                .borderRadius(3)
                                .borderSize(1)
                                .borderLineStyle(LineStyle.SOLID)
                                .childrenLayoutStrategy(new DiagramBuilders().newFreeFormLayoutStrategyDescription()
                                        .build())
                                .build()
                )
                .insideLabel(this.getInsideLabel(colorProvider))
                .build();
    }

    private InsideLabelDescription getInsideLabel(IColorProvider colorProvider) {
        return new DiagramBuilders()
                .newInsideLabelDescription()
                .labelExpression("aql:self.name")
                .textAlign(LabelTextAlign.LEFT)
                .position(InsideLabelPosition.TOP_CENTER)
                .style(
                        new DiagramBuilders()
                                .newInsideLabelStyle()
                                .fontSize(14)
                                .italic(false)
                                .bold(false)
                                .underline(false)
                                .strikeThrough(false)
                                .borderColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_DARK))
                                .borderRadius(3)
                                .borderSize(0)
                                .borderLineStyle(LineStyle.SOLID)
                                .labelColor(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_DARK))
                                .background(colorProvider.getColor(SiriusWebE2EColorPaletteBuilderProvider.COLOR_TRANSPARENT))
                                .withHeader(true)
                                .headerSeparatorDisplayMode(HeaderSeparatorDisplayMode.ALWAYS)
                                .build()
                )
                .build();
    }

}
