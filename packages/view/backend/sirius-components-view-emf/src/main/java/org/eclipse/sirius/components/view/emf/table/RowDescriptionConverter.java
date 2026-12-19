/*******************************************************************************
 * Copyright (c) 2025 Obeo.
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
package org.eclipse.sirius.components.view.emf.table;

import static org.eclipse.sirius.components.view.emf.form.ViewFormDescriptionConverter.VARIABLE_MANAGER;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.interpreter.Result;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.tables.descriptions.LineDescription;
import org.eclipse.sirius.components.tables.descriptions.PaginatedData;
import org.eclipse.sirius.components.view.emf.ViewIconURLsProvider;

/**
 * Converts a View-based line description into an equivalent LineDescription.
 *
 * @author frouene
 */
public class RowDescriptionConverter {

    private final ITableIdProvider tableIdProvider;

    private final Function<VariableManager, String> semanticTargetIdProvider;

    private final Function<VariableManager, String> semanticTargetKindProvider;

    public RowDescriptionConverter(ITableIdProvider tableIdProvider, Function<VariableManager, String> semanticTargetIdProvider, Function<VariableManager, String> semanticTargetKindProvider) {
        this.tableIdProvider = Objects.requireNonNull(tableIdProvider);
        this.semanticTargetIdProvider = Objects.requireNonNull(semanticTargetIdProvider);
        this.semanticTargetKindProvider = Objects.requireNonNull(semanticTargetKindProvider);
    }

    public LineDescription convert(org.eclipse.sirius.components.view.table.RowDescription rowDescription, AQLInterpreter interpreter) {
        return LineDescription.newLineDescription(this.tableIdProvider.getId(rowDescription))
                .targetObjectIdProvider(this.semanticTargetIdProvider)
                .targetObjectKindProvider(this.semanticTargetKindProvider)
                .semanticElementsProvider(this.getRowSemanticElementsProvider(rowDescription, interpreter))
                .headerLabelProvider(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getHeaderLabelExpression()).asString().orElse(""))
                .headerIconURLsProvider(new ViewIconURLsProvider(interpreter, rowDescription.getHeaderIconExpression()).compose(this::createExpressionContext))
                .headerIndexLabelProvider(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getHeaderIndexLabelExpression()).asString().orElse(""))
                .isResizablePredicate(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getIsResizableExpression()).asBoolean().orElse(false))
                .initialHeightProvider(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getInitialHeightExpression()).asInt().orElse(-1))
                .depthLevelProvider(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getDepthLevelExpression()).asInt().orElse(0))
                .hasChildrenProvider(variableManager -> this.evaluate(interpreter, variableManager, rowDescription.getHasChildrenExpression()).asBoolean().orElse(false))
                .build();
    }

    private Function<VariableManager, PaginatedData> getRowSemanticElementsProvider(org.eclipse.sirius.components.view.table.RowDescription elementDescription, AQLInterpreter interpreter) {
        return variableManager -> this.evaluate(interpreter, variableManager, elementDescription.getSemanticCandidatesExpression())
                .asObject()
                .filter(PaginatedData.class::isInstance)
                .map(PaginatedData.class::cast)
                .orElseGet(() -> new PaginatedData(List.of(), false, false, 0));
    }

    private VariableManager createExpressionContext(VariableManager variableManager) {
        VariableManager childVariableManager = variableManager.createChild();
        childVariableManager.put(VARIABLE_MANAGER, variableManager);
        return childVariableManager;
    }

    private Result evaluate(AQLInterpreter interpreter, VariableManager variableManager, String expression) {
        return interpreter.evaluateExpression(this.createExpressionContext(variableManager).getVariables(), expression);
    }
}
