/*******************************************************************************
 * Copyright (c) 2024, 2026 Obeo.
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
package org.eclipse.sirius.web.application.project.data.versioning.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

/**
 * REST DataIdentity DTO.
 *
 * @author arichard
 */
@Schema(name = "DataIdentity", description = "DataIdentity is a subclass of Record that represents a unique, version-independent representation of Data through its lifecycle. A DataIdentity is associated with 1 or more DataVersion records that represent different versions of the same Data.")
public record RestDataIdentity(

        @Schema(requiredMode = RequiredMode.REQUIRED, description = "The UUID assigned to the record")
        @JsonProperty("@id")
        UUID id,

        @Schema(requiredMode = RequiredMode.REQUIRED, description = "DataIdentity")
        @JsonProperty("@type")
        String type,

        @Schema(requiredMode = RequiredMode.REQUIRED, description = "Other identifiers for the record, especially if the record was created or represented in other software applications or databases")
        List<String> alias,

        @Schema(requiredMode = RequiredMode.REQUIRED, types = { "string", "null" }, description = "The statement that provides details about the record")
        String description,

        @Schema(requiredMode = RequiredMode.REQUIRED, types = { "string", "null" }, description = "The human-friendly identifier of the record")
        String name) {

    public RestDataIdentity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(type);
        Objects.requireNonNull(alias);
        // description can be null
        // name can be null
    }

    public RestDataIdentity(UUID id) {
        this(id, "DataIdentity", List.of(), null, null);
    }
}
