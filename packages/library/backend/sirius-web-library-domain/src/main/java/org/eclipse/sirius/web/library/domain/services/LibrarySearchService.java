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
package org.eclipse.sirius.web.library.domain.services;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.SemanticData;
import org.eclipse.sirius.web.library.domain.Library;
import org.eclipse.sirius.web.library.domain.LibraryId;
import org.eclipse.sirius.web.library.domain.repositories.ILibraryRepository;
import org.eclipse.sirius.web.library.domain.services.api.ILibrarySearchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Service;

/**
 * Used to retrieve libraries.
 *
 * @author gdaniel
 */
@Service
public class LibrarySearchService implements ILibrarySearchService {

    private final ILibraryRepository libraryRepository;

    public LibrarySearchService(ILibraryRepository libraryRepository) {
        this.libraryRepository = Objects.requireNonNull(libraryRepository);
    }

    @Override
    public Page<Library> findAll(Pageable pageable) {
        return this.libraryRepository.findAll(pageable);
    }

    @Override
    public boolean existsById(LibraryId libraryId) {
        return this.libraryRepository.existsById(libraryId);
    }

    @Override
    public Optional<Library> findById(LibraryId libraryId) {
        return this.libraryRepository.findById(libraryId);
    }

    @Override
    public List<Library> findAllById(Iterable<LibraryId> libraryIds) {
        return this.libraryRepository.findAllById(libraryIds);
    }

    @Override
    public Optional<Library> findBySemanticData(AggregateReference<SemanticData, UUID> semanticData) {
        return this.libraryRepository.findBySemanticDataId(semanticData.getId());
    }

    @Override
    public List<Library> findAllBySemanticData(List<AggregateReference<SemanticData, UUID>> semanticData) {
        List<Library> result = List.of();
        if (!semanticData.isEmpty()) {
            result = this.libraryRepository.findAllBySemanticDataId(semanticData.stream().map(AggregateReference::getId).toList());
        }
        return result;
    }

    @Override
    public Page<Library> findAllByNamespaceAndName(String namespace, String name, Pageable pageable) {
        return this.libraryRepository.findAllByNamespaceAndName(namespace, name, pageable);
    }
}
