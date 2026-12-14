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
package org.eclipse.sirius.web.application.views.explorer.services.api;

import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.trees.description.TreeDescription;

/**
 * Configures the labels, icons and decorators of the explorer description.
 *
 * @author frouene
 * @since v2026.12.0
 */
public interface IExplorerRenderingDescriptionProvider {

    /**
     * Configures the labels, icons and decorators on the given builder.
     *
     * @param builder
     *            the explorer description builder
     * @param editingContext
     *            the editing context used to compute tree item decorators
     * @since v2026.12.0
     */
    void configure(TreeDescription.Builder builder, IEditingContext editingContext);
}
