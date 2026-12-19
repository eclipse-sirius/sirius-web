/*******************************************************************************
 * Copyright (c) 2025 CEA LIST.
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
package org.eclipse.sirius.web.services.tables;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IEditingContextProcessor;
import org.eclipse.sirius.components.emf.ResourceMetadataAdapter;
import org.eclipse.sirius.components.emf.services.IDAdapter;
import org.eclipse.sirius.components.emf.services.JSONResourceFactory;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.builder.generated.table.TableBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilder;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.eclipse.sirius.components.view.emf.table.TableIdProvider;
import org.eclipse.sirius.components.view.table.TableDescription;
import org.eclipse.sirius.emfjson.resource.JsonResource;
import org.eclipse.sirius.web.application.editingcontext.EditingContext;
import org.eclipse.sirius.web.services.OnStudioTests;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Service;

/**
 * Used to provide a minimal view based table description to tests.
 *
 * @author frouene
 */
@Service
@Conditional(OnStudioTests.class)
@SuppressWarnings("checkstyle:MultipleStringLiterals")
public class MinimalViewTableDescriptionProvider implements IEditingContextProcessor, IJavaServiceProvider {

    private final TableIdProvider tableIdProvider;

    private final View view;

    private TableDescription tableDescription;

    public MinimalViewTableDescriptionProvider(TableIdProvider tableIdProvider) {
        this.tableIdProvider = Objects.requireNonNull(tableIdProvider);
        this.view = this.createView();
    }

    public String getRepresentationDescriptionId() {
        return this.tableIdProvider.getId(this.tableDescription);
    }

    @Override
    public void preProcess(IEditingContext editingContext) {
        if (editingContext instanceof EditingContext siriusWebEditingContext) {
            siriusWebEditingContext.getViews().add(this.view);
        }
    }

    private View createView() {
        ViewBuilder viewBuilder = new ViewBuilder();
        View newView = viewBuilder.build();
        newView.getDescriptions().add(this.createTableDescription());

        newView.eAllContents().forEachRemaining(eObject -> {
            eObject.eAdapters().add(new IDAdapter(UUID.nameUUIDFromBytes(EcoreUtil.getURI(eObject).toString().getBytes())));
        });

        String resourcePath = UUID.nameUUIDFromBytes("MinimalViewTableDescription".getBytes()).toString();
        JsonResource resource = new JSONResourceFactory().createResourceFromPath(resourcePath);
        resource.eAdapters().add(new ResourceMetadataAdapter("MinimalViewTableDescription"));
        resource.getContents().add(newView);

        return newView;
    }

    private TableDescription createTableDescription() {

        var columnDescription = new TableBuilders().newColumnDescription()
                .semanticCandidatesExpression("aql:Sequence{'Name'}")
                .headerLabelExpression("aql:self")
                .build();

        var rowDescription = new TableBuilders().newRowDescription()
                .semanticCandidatesExpression(
                        "aql:self.eAllContents()->toPaginatedData(cursor,direction,size)")
                .headerLabelExpression("aql:variableManager.parentSelf().name + ' / ' + self.name")
                .depthLevelExpression("0")
                .build();


        var nameCellDescription = new TableBuilders().newCellDescription()
                .preconditionExpression("aql:true")
                .valueExpression("aql:self.name")
                .cellWidgetDescription(new TableBuilders().newCellTextfieldWidgetDescription()
                        .build())
                .build();


        this.tableDescription = new TableBuilders().newTableDescription()
                .domainType("papaya::Package")
                .titleExpression("Minimal View Package Table")
                .columnDescriptions(columnDescription)
                .rowDescription(rowDescription)
                .cellDescriptions(nameCellDescription)
                .build();

        return this.tableDescription;
    }

    @Override
    public List<Class<?>> getServiceClasses(View candidate) {
        if (candidate == this.view) {
            return List.of(RowServices.class);
        }
        return List.of();
    }

    /**
     * Java service contributed to the minimal table view.
     */
    public static class RowServices {
        public EObject parentSelf(VariableManager manager) {
            return manager.getParent().get(RepresentationVariables.SELF.name(), EObject.class).orElseThrow();
        }
    }
}
