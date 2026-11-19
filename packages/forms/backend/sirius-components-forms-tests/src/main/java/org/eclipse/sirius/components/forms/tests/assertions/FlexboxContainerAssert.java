/*******************************************************************************
 * Copyright (c) 2026 Obeo.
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
package org.eclipse.sirius.components.forms.tests.assertions;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.AbstractAssert;
import org.eclipse.sirius.components.forms.FlexboxContainer;

/**
 * Assertions for the layout of a flexbox container.
 *
 * @author frouene
 * @since v2027.2.0
 */
public class FlexboxContainerAssert extends AbstractAssert<FlexboxContainerAssert, FlexboxContainer> {

    public FlexboxContainerAssert(FlexboxContainer flexboxContainer) {
        super(flexboxContainer, FlexboxContainerAssert.class);
    }

    public FlexboxContainerAssert hasAlignItems(String alignItems) {
        assertThat(this.actual.getAlignItems()).as("alignItems").isEqualTo(alignItems);
        return this;
    }

    public FlexboxContainerAssert hasJustifyContent(String justifyContent) {
        assertThat(this.actual.getJustifyContent()).as("justifyContent").isEqualTo(justifyContent);
        return this;
    }

    public FlexboxContainerAssert hasFlexGrow(int flexGrow) {
        assertThat(this.actual.getFlexGrow()).as("flexGrow").isEqualTo(flexGrow);
        return this;
    }

    public FlexboxContainerAssert hasMargin(String margin) {
        assertThat(this.actual.getMargin()).as("margin").isEqualTo(margin);
        return this;
    }

    public FlexboxContainerAssert hasPadding(String padding) {
        assertThat(this.actual.getPadding()).as("padding").isEqualTo(padding);
        return this;
    }

    public FlexboxContainerAssert hasGap(String gap) {
        assertThat(this.actual.getGap()).as("gap").isEqualTo(gap);
        return this;
    }
}
