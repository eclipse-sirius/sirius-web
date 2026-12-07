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
package org.eclipse.sirius.web.application.controllers.trees;

import java.util.Objects;
import java.util.UUID;

import org.eclipse.sirius.components.collaborative.trees.dto.DeleteTreeItemInput;
import org.eclipse.sirius.components.trees.tests.graphql.DeleteTreeItemMutationRunner;
import org.springframework.stereotype.Service;

/**
 * Executes explorer deletion mutations.
 *
 * @author frouene
 * @since v2026.12.0
 */
@Service
public class DeleteTreeItemExecutor {

    private final DeleteTreeItemMutationRunner deleteTreeItemMutationRunner;

    public DeleteTreeItemExecutor(DeleteTreeItemMutationRunner deleteTreeItemMutationRunner) {
        this.deleteTreeItemMutationRunner = Objects.requireNonNull(deleteTreeItemMutationRunner);
    }

    public DeleteTreeItemAssert execute(String editingContextId, String representationId, UUID treeItemId) {
        var input = new DeleteTreeItemInput(UUID.randomUUID(), editingContextId, representationId, treeItemId);
        return new DeleteTreeItemAssert(this.deleteTreeItemMutationRunner.run(input));
    }
}
