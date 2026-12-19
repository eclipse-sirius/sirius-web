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

import org.eclipse.sirius.components.trees.description.TreeDescription;

/**
 * Configures the interaction predicates and handlers of the explorer description.
 *
 * @author frouene
 * @since v2026.12.0
 */
public interface IExplorerInteractionDescriptionProvider {

    /**
     * Configures the interaction predicates and handlers on the given builder.
     *
     * @param builder
     *            the explorer description builder
     * @since v2026.12.0
     */
    void configure(TreeDescription.Builder builder);
}
