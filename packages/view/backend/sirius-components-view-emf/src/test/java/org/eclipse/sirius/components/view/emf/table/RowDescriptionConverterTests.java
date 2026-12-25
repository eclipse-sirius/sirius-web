/*******************************************************************************
 * Copyright (c) 2026 Eclipse Sirius contributors.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *     OpenAI Codex - table row variable tests
 *******************************************************************************/
package org.eclipse.sirius.components.view.emf.table;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.tables.components.LineComponent;
import org.eclipse.sirius.components.tables.components.LineComponentProps;
import org.eclipse.sirius.components.tables.components.LinesRequestor;
import org.eclipse.sirius.components.tables.elements.LineElementProps;
import org.eclipse.sirius.components.tables.renderer.TableRenderingCache;
import org.eclipse.sirius.components.view.table.TableFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests the execution context of View table row expressions.
 *
 * @author OpenAI Codex
 */
public class RowDescriptionConverterTests {

    private static final String PREFIX = "prefix";

    private final RowDescriptionConverter converter = new RowDescriptionConverter(new ITableIdProvider.NoOp(),
            manager -> manager.get(RepresentationVariables.SELF.name(), EClass.class).orElseThrow().getName(), manager -> "kind");

    private final AQLInterpreter interpreter = new AQLInterpreter(List.of(RowServices.class), List.of());

    @Test
    public void renderedRowsCanAccessTheTableAndTheirOwnSemanticElement() {
        var description = TableFactory.eINSTANCE.createRowDescription();
        description.setHeaderLabelExpression("aql:variableManager.parentSelf().name + ' / ' + self.name");
        description.setHeaderIndexLabelExpression("aql:rowIndex.toString()");
        description.setHeaderIconExpression("aql:Sequence{variableManager.parentSelf().name}");
        description.setInitialHeightExpression("aql:20");
        description.setIsResizableExpression("aql:true");
        description.setDepthLevelExpression("aql:0");
        description.setHasChildrenExpression("aql:false");
        var line = this.converter.convert(description, this.interpreter);
        var table = new VariableManager();
        table.put(RepresentationVariables.SELF.name(), this.type("Table"));
        var originalVariables = table.getVariables();
        var props = new LineComponentProps(table, line, List.of(), new LinesRequestor(List.of()), new TableRenderingCache(), "parent", List.of(this.type("One"), this.type("Two")), List.of());

        var rows = new LineComponent(props).render().getProps().getChildren().stream()
                .map(element -> (LineElementProps) element.getProps())
                .toList();

        assertThat(rows).extracting(LineElementProps::headerLabel).containsExactly("Table / One", "Table / Two");
        assertThat(rows).extracting(LineElementProps::headerIndexLabel).containsExactly("0", "1");
        assertThat(rows.getFirst().headerIconURLs()).containsExactly("Table");
        assertThat(table.getVariables()).isEqualTo(originalVariables);
    }

    @Test
    public void nestedContextsKeepInheritedVariablesAndTablesIsolated() {
        var description = TableFactory.eINSTANCE.createRowDescription();
        description.setHeaderLabelExpression("aql:variableManager.inheritedPrefix() + variableManager.parentSelf().name + ' / ' + self.name");
        var line = this.converter.convert(description, this.interpreter);
        var root = new VariableManager();
        root.put(PREFIX, "Root ");
        var first = this.row(root, "First");
        var second = this.row(root, "Second");
        var originalVariables = first.getVariables();

        assertThat(line.getHeaderLabelProvider().apply(first)).isEqualTo("Root First / A");
        assertThat(line.getHeaderLabelProvider().apply(second)).isEqualTo("Root Second / A");
        assertThat(first.getVariables()).isEqualTo(originalVariables);
        assertThat(root.getVariables()).containsOnlyKeys(PREFIX);
    }

    @Test
    public void rowExpressionsCanStillUseSelfAlone() {
        var description = TableFactory.eINSTANCE.createRowDescription();
        description.setHeaderLabelExpression("aql:self.name");
        var line = this.converter.convert(description, this.interpreter);

        assertThat(line.getHeaderLabelProvider().apply(this.row(new VariableManager(), "Parent"))).isEqualTo("A");
    }

    private VariableManager row(VariableManager root, String name) {
        var table = root.createChild();
        table.put(RepresentationVariables.SELF.name(), this.type(name));
        var row = table.createChild();
        row.put(RepresentationVariables.SELF.name(), this.type("A"));
        row.put(PREFIX, "Local");
        return row;
    }

    private EClass type(String name) {
        var type = EcoreFactory.eINSTANCE.createEClass();
        type.setName(name);
        return type;
    }

    /**
     * Java services contributed by the test studio.
     */
    public static class RowServices {
        public EObject parentSelf(VariableManager manager) {
            return manager.getParent().get(RepresentationVariables.SELF.name(), EObject.class).orElseThrow();
        }

        public String inheritedPrefix(VariableManager manager) {
            return manager.getParent().get(PREFIX, String.class).orElseThrow();
        }
    }
}
