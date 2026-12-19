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
package org.eclipse.sirius.web.library.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * Identifies a library by its namespace, name, and version.
 *
 * @author gdaniel
 */
public record LibraryId(String namespace, String name, String version) {

    public LibraryId {
        Objects.requireNonNull(namespace);
        Objects.requireNonNull(name);
        Objects.requireNonNull(version);
    }

    public static Optional<LibraryId> fromString(String value) {
        Optional<LibraryId> result = Optional.empty();
        int versionSeparator = value.lastIndexOf('@');
        int nameSeparator = value.indexOf(':');
        if (nameSeparator > 0 && versionSeparator > nameSeparator) {
            result = Optional.of(new LibraryId(value.substring(0, nameSeparator), value.substring(nameSeparator + 1, versionSeparator), value.substring(versionSeparator + 1)));
        }
        return result;
    }

    @Override
    public String toString() {
        return this.namespace + ":" + this.name + "@" + this.version;
    }
}
