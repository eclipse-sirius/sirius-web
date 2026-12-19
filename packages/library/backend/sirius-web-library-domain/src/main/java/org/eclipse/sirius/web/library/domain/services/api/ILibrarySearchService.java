/*******************************************************************************
 * Copyright (c) 2025, 2026 Obeo.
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
package org.eclipse.sirius.web.library.domain.services.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.SemanticData;
import org.eclipse.sirius.web.library.domain.Library;
import org.eclipse.sirius.web.library.domain.LibraryId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;

/**
 * Used to retrieve libraries.
 *
 * @author gdaniel
 */
public interface ILibrarySearchService {

    Page<Library> findAll(Pageable pageable);

    boolean existsById(LibraryId libraryId);

    Optional<Library> findById(LibraryId libraryId);

    List<Library> findAllById(Iterable<LibraryId> libraryIds);

    Optional<Library> findBySemanticData(AggregateReference<SemanticData, UUID> semanticData);

    List<Library> findAllBySemanticData(List<AggregateReference<SemanticData, UUID>> semanticData);

    Page<Library> findAllByNamespaceAndName(String namespace, String name, Pageable pageable);
}
