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

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.core.api.SuccessPayload;
import org.eclipse.sirius.components.graphql.tests.api.GraphQLResult;
import org.eclipse.sirius.components.representations.Message;

/**
 * Assertions on the success and feedback of an explorer deletion.
 *
 * @author frouene
 * @since v2026.12.0
 */
public class DeleteTreeItemAssert {

    private final GraphQLResult result;

    public DeleteTreeItemAssert(GraphQLResult result) {
        this.result = Objects.requireNonNull(result);
    }

    public DeleteTreeItemAssert isSuccess() {
        assertThat(this.result.errors()).isEmpty();
        String typename = JsonPath.read(this.result.data(), "$.data.deleteTreeItem.__typename");
        assertThat(typename).isEqualTo(SuccessPayload.class.getSimpleName());
        return this;
    }

    public DeleteTreeItemAssert hasMessages(Message... expectedMessages) {
        List<String> bodies = JsonPath.read(this.result.data(), "$.data.deleteTreeItem.messages[*].body");
        List<String> levels = JsonPath.read(this.result.data(), "$.data.deleteTreeItem.messages[*].level");
        assertThat(bodies).containsExactly(Arrays.stream(expectedMessages).map(Message::body).toArray(String[]::new));
        assertThat(levels).containsExactly(Arrays.stream(expectedMessages).map(message -> message.level().name()).toArray(String[]::new));
        return this;
    }
}
