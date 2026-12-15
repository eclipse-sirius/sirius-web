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
package org.eclipse.sirius.web.tests.services.workbench;

import java.util.Objects;

import org.eclipse.sirius.components.graphql.tests.EditingContextEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.graphql.DetailsEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.graphql.RelatedElementsEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.graphql.RelatedViewsEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.graphql.ValidationEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.services.explorer.ExplorerEventSubscriptionRunner;
import org.springframework.stereotype.Service;

/**
 * Utility class used to configure the workbench for the tests.
 *
 * @author sbegaudeau
 */
@Service
public class GivenWorkbench {

    private final EditingContextEventSubscriptionRunner editingContextEventSubscriptionRunner;

    private final ExplorerEventSubscriptionRunner explorerEventSubscriptionRunner;

    private final ValidationEventSubscriptionRunner validationEventSubscriptionRunner;

    private final DetailsEventSubscriptionRunner detailsEventSubscriptionRunner;

    private final RelatedElementsEventSubscriptionRunner relatedElementsEventSubscriptionRunner;

    private final RelatedViewsEventSubscriptionRunner relatedViewsEventSubscriptionRunner;

    public GivenWorkbench(
            EditingContextEventSubscriptionRunner editingContextEventSubscriptionRunner,
            ExplorerEventSubscriptionRunner explorerEventSubscriptionRunner,
            ValidationEventSubscriptionRunner validationEventSubscriptionRunner,
            DetailsEventSubscriptionRunner detailsEventSubscriptionRunner,
            RelatedElementsEventSubscriptionRunner relatedElementsEventSubscriptionRunner,
            RelatedViewsEventSubscriptionRunner relatedViewsEventSubscriptionRunner
    ) {
        this.editingContextEventSubscriptionRunner = Objects.requireNonNull(editingContextEventSubscriptionRunner);
        this.explorerEventSubscriptionRunner = Objects.requireNonNull(explorerEventSubscriptionRunner);
        this.validationEventSubscriptionRunner = Objects.requireNonNull(validationEventSubscriptionRunner);
        this.detailsEventSubscriptionRunner = Objects.requireNonNull(detailsEventSubscriptionRunner);
        this.relatedElementsEventSubscriptionRunner = Objects.requireNonNull(relatedElementsEventSubscriptionRunner);
        this.relatedViewsEventSubscriptionRunner = Objects.requireNonNull(relatedViewsEventSubscriptionRunner);
    }

    public Workbench.Builder onEditingContext(String editingContextId) {
        return new Workbench.Builder(editingContextId)
                .editingContextEventSubscriptionRunner(editingContextEventSubscriptionRunner)
                .explorerEventSubscriptionRunner(explorerEventSubscriptionRunner)
                .validationEventSubscriptionRunner(validationEventSubscriptionRunner)
                .detailsEventSubscriptionRunner(detailsEventSubscriptionRunner)
                .relatedElementsEventSubscriptionRunner(relatedElementsEventSubscriptionRunner)
                .representationsEventSubscriptionRunner(relatedViewsEventSubscriptionRunner);
    }
}
