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
package org.eclipse.sirius.web.application.views.viewsexplorer.dto;

import org.eclipse.sirius.components.collaborative.workbenchconfiguration.dto.IViewConfiguration;

/**
 * The configuration of the views explorer view.
 *
 * @param id The identifier of the view
 * @param isActive Whether the view is active by default
 * @param defaultExpandedDepth The number of levels of the tree expanded by default, 0 to keep everything collapsed
 *
 * @author mbats
 * @since 2027.2.0
 */
public record ViewsExplorerViewConfiguration(String id, boolean isActive, int defaultExpandedDepth) implements IViewConfiguration {
}
