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
package org.eclipse.sirius.components.forms;

import java.util.Objects;

/**
 * Alignment possibility for justifyContent properties.
 *
 * @author frouene
 * @since v2027.2.0
 */
public enum FlexboxJustifyContent {
    STRETCH("stretch"),
    START("start"),
    CENTER("center"),
    END("end"),
    FLEX_START("flex-start"),
    FLEX_END("flex-end"),
    LEFT("left"),
    RIGHT("right"),
    NORMAL("normal"),
    SPACE_BETWEEN("space-between"),
    SPACE_AROUND("space-around"),
    SPACE_EVENLY("space-evenly");

    private final String justifyContent;

    FlexboxJustifyContent(String justifyContent) {
        this.justifyContent = Objects.requireNonNull(justifyContent);
    }

    @Override
    public String toString() {
        return this.justifyContent;
    }
}
