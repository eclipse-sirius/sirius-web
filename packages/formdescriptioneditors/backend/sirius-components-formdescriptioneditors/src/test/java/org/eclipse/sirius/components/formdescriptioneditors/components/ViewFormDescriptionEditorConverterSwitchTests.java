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
package org.eclipse.sirius.components.formdescriptioneditors.components;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;

import org.eclipse.sirius.components.formdescriptioneditors.description.FormDescriptionEditorDescription;
import org.eclipse.sirius.components.forms.description.FlexboxContainerDescription;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.form.FormFactory;
import org.eclipse.sirius.components.view.form.ImageDescription;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The test class for {@link ViewFormDescriptionEditorConverterSwitch}.
 *
 * @author arichard
 */
public class ViewFormDescriptionEditorConverterSwitchTests {

    private static final String NAME = "Name";

    private static final String LABEL_EXPRESSION = "Label";

    private static final String AQL_EXPRESSION = "aql:";

    private static final String BLANK_STRING = "  ";

    private static final String DEFAULT_LABEL = "defaultLabel";

    private static Stream<Arguments> notValidValues() {
        // @formatter:off
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(null, ""),
                Arguments.of("", null),
                Arguments.of(null, BLANK_STRING),
                Arguments.of(BLANK_STRING, null),
                Arguments.of("", ""),
                Arguments.of(BLANK_STRING, BLANK_STRING),
                Arguments.of(null, AQL_EXPRESSION),
                Arguments.of("", AQL_EXPRESSION),
                Arguments.of(BLANK_STRING, AQL_EXPRESSION));
        // @formatter:on
    }

    private static Stream<Arguments> validLabelExpressionValues() {
        // @formatter:off
        return Stream.of(
                Arguments.of(null, LABEL_EXPRESSION),
                Arguments.of("", LABEL_EXPRESSION),
                Arguments.of(BLANK_STRING, LABEL_EXPRESSION),
                Arguments.of(NAME, LABEL_EXPRESSION));
        // @formatter:on
    }

    private static Stream<Arguments> notValidLabelExpressionValues() {
        // @formatter:off
        return Stream.of(
                Arguments.of(NAME, null),
                Arguments.of(NAME, ""),
                Arguments.of(NAME, BLANK_STRING),
                Arguments.of(NAME, AQL_EXPRESSION));
        // @formatter:on
    }

    @ParameterizedTest
    @MethodSource("notValidValues")
    public void testWidgetLabelWithNotValidValues(String name, String labelExpression) {
        assertThat(this.callGetWidgetLabel(name, labelExpression)).isEqualTo(DEFAULT_LABEL);
    }

    @ParameterizedTest
    @MethodSource("validLabelExpressionValues")
    public void testWidgetLabelWithValidLabelExpressionValues(String name, String labelExpression) {
        assertThat(this.callGetWidgetLabel(name, labelExpression)).isEqualTo(LABEL_EXPRESSION);
    }

    @ParameterizedTest
    @MethodSource("notValidLabelExpressionValues")
    public void testWidgetLabelWithNotValidLabelExpressionValues(String name, String labelExpression) {
        assertThat(this.callGetWidgetLabel(name, labelExpression)).isEqualTo(NAME);
    }

    private String callGetWidgetLabel(String name, String labelExpression) {
        ImageDescription viewWidgetDescription = FormFactory.eINSTANCE.createImageDescription();
        viewWidgetDescription.setName(name);
        viewWidgetDescription.setLabelExpression(labelExpression);
        ViewFormDescriptionEditorConverterSwitch converter = new ViewFormDescriptionEditorConverterSwitch(null, null, null);
        return converter.getWidgetLabel(viewWidgetDescription, DEFAULT_LABEL);
    }

    @Test
    public void givenFlexboxContainerWithSpacingWhenConvertedThenSpacingIsPreserved() {
        var container = FormFactory.eINSTANCE.createFlexboxContainerDescription();
        container.setMargin("0 12px");
        container.setPadding("1rem 2rem");
        container.setGap("8px 16px");

        var description = this.convertFlexboxContainer(container);

        assertThat(description.getMargin()).isEqualTo(container.getMargin());
        assertThat(description.getPadding()).isEqualTo(container.getPadding());
        assertThat(description.getGap()).isEqualTo(container.getGap());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK_STRING)
    public void givenFlexboxContainerWithMissingOrBlankSpacingWhenConvertedThenSpacingIsUnset(String spacing) {
        var container = FormFactory.eINSTANCE.createFlexboxContainerDescription();
        container.setMargin(spacing);
        container.setPadding(spacing);
        container.setGap(spacing);

        var description = this.convertFlexboxContainer(container);

        assertThat(description.getMargin()).isNull();
        assertThat(description.getPadding()).isNull();
        assertThat(description.getGap()).isNull();
    }

    private FlexboxContainerDescription convertFlexboxContainer(org.eclipse.sirius.components.view.form.FlexboxContainerDescription container) {
        var editor = FormDescriptionEditorDescription.newFormDescriptionEditorDescription("editor")
                .label("Editor")
                .canCreatePredicate(vm -> true)
                .targetObjectIdProvider(vm -> "container")
                .iconURLsProvider(vm -> List.of())
                .build();
        var converter = new ViewFormDescriptionEditorConverterSwitch(editor, new VariableManager(), null);

        return (FlexboxContainerDescription) converter.doSwitch(container);
    }
}
