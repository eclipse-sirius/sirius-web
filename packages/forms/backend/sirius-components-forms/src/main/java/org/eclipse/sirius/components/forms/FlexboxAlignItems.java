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
 * Alignment possibility for alignItems properties.
 *
 * @author frouene
 * @since v2027.2.0
 */
public enum FlexboxAlignItems {
    STRETCH("stretch"),
    NORMAL("normal"),
    FLEX_START("flex-start"),
    FLEX_END("flex-end"),
    CENTER("center"),
    START("start"),
    END("end"),
    SELF_START("self-start"),
    SELF_END("self-end");

    private final String alignItems;

    FlexboxAlignItems(String alignItems) {
        this.alignItems = Objects.requireNonNull(alignItems);
    }

    @Override
    public String toString() {
        return this.alignItems;
    }
}
