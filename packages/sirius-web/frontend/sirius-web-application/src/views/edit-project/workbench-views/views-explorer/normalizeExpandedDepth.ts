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

// The tree only contains two levels of groups: the representation kinds and the representation description types
const MAX_EXPANDED_DEPTH = 2;

/**
 * The depth can come from the URL and it is used to compute the depth of the GraphQL subscription, as a result it has
 * to be a valid number of levels of the tree.
 */
export const normalizeExpandedDepth = (depth: unknown): number => {
  if (typeof depth !== 'number' || !Number.isInteger(depth)) {
    return 0;
  }
  return Math.min(Math.max(depth, 0), MAX_EXPANDED_DEPTH);
};
