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
package org.eclipse.sirius.components.tables.components;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.tables.descriptions.LineDescription;
import org.eclipse.sirius.components.tables.descriptions.TableDescription;
import org.eclipse.sirius.components.tables.elements.LineElementProps;
import org.eclipse.sirius.components.tables.renderer.TableRenderingCache;
import org.junit.jupiter.api.Test;

/**
 * Tests the variables available when rendering table rows.
 *
 * @author OpenAI Codex
 */
public class LineComponentTests {

    @Test
    public void rowExpressionsCanAccessBothRowAndTableTargets() {
        var parent = new VariableManager();
        parent.put(VariableManager.SELF, "table");
        parent.put(TableDescription.TABLE_TARGET_OBJECT, "outer table");
        var lineDescription = LineDescription.newLineDescription("line")
                .targetObjectIdProvider(variables -> variables.get(VariableManager.SELF, String.class).orElseThrow())
                .targetObjectKindProvider(variables -> "kind")
                .semanticElementsProvider(variables -> null)
                .headerLabelProvider(variables -> variables.get(TableDescription.TABLE_TARGET_OBJECT, String.class).orElseThrow()
                        + " / " + variables.get(VariableManager.SELF, String.class).orElseThrow())
                .headerIconURLsProvider(variables -> List.of())
                .headerIndexLabelProvider(variables -> variables.get("rowIndex", Integer.class).orElseThrow().toString())
                .initialHeightProvider(variables -> 20)
                .isResizablePredicate(variables -> true)
                .depthLevelProvider(variables -> 0)
                .hasChildrenProvider(variables -> false)
                .build();
        var props = new LineComponentProps(parent, lineDescription, List.of(), new LinesRequestor(List.of()), new TableRenderingCache(), "parent", List.of("first", "second"), List.of());

        var children = new LineComponent(props).render().getProps().getChildren();

        assertThat(children).hasSize(2);
        assertThat(((LineElementProps) children.get(0).getProps()).headerLabel()).isEqualTo("table / first");
        assertThat(((LineElementProps) children.get(1).getProps()).headerLabel()).isEqualTo("table / second");
        assertThat(parent.get(VariableManager.SELF, String.class)).contains("table");
        assertThat(parent.get(TableDescription.TABLE_TARGET_OBJECT, String.class)).contains("outer table");
    }
}
