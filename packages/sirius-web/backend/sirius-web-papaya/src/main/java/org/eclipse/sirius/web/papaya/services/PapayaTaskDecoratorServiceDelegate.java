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
package org.eclipse.sirius.web.papaya.services;

import java.util.List;

import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.papaya.Task;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.trees.TreeItemDecorator;
import org.eclipse.sirius.web.application.views.explorer.services.api.IExplorerDecoratorServiceDelegate;
import org.springframework.stereotype.Service;

/**
 * Shows completion and priority for Papaya tasks in the Explorer.
 *
 * @author pcdavid
 */
@Service
public class PapayaTaskDecoratorServiceDelegate implements IExplorerDecoratorServiceDelegate {

    private static final TreeItemDecorator COMPLETION_DECORATOR = new TreeItemDecorator(List.of("/icons/papaya/task-completed.svg"), "");

    @Override
    public boolean canHandle(IEditingContext editingContext, Object object, VariableManager variableManager) {
        return object instanceof Task;
    }

    @Override
    public List<TreeItemDecorator> getDecorators(IEditingContext editingContext, Object object, VariableManager variableManager) {
        List<TreeItemDecorator> decorators = List.of();
        if (object instanceof Task task) {
            var priorityDecorator = new TreeItemDecorator(List.of("/icons/papaya/task-priority.svg"), task.getPriority().getLiteral());
            if (task.isDone()) {
                decorators = List.of(COMPLETION_DECORATOR, priorityDecorator);
            } else {
                decorators = List.of(priorityDecorator);
            }
        }
        return decorators;
    }
}
