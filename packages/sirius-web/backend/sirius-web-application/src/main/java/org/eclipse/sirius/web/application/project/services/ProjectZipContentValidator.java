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
package org.eclipse.sirius.web.application.project.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.eclipse.sirius.components.core.api.IEditingContextSearchService;
import org.eclipse.sirius.web.application.project.services.api.IProjectZipContentValidator;
import org.eclipse.sirius.web.core.domain.results.Failure;
import org.eclipse.sirius.web.core.domain.results.IResult;
import org.eclipse.sirius.web.core.domain.results.Success;
import org.eclipse.sirius.web.domain.services.api.IMessageService;
import org.eclipse.sirius.web.library.domain.Library;
import org.eclipse.sirius.web.library.domain.LibraryId;
import org.eclipse.sirius.web.library.domain.services.api.ILibrarySearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Used to validate the content of the zipped project.
 *
 * @author sbegaudeau
 */
@Service
public class ProjectZipContentValidator implements IProjectZipContentValidator {

    private final IEditingContextSearchService editingContextSearchService;

    private final ILibrarySearchService librarySearchService;

    private final IMessageService messageService;

    private final Logger logger = LoggerFactory.getLogger(ProjectZipContentValidator.class);

    public ProjectZipContentValidator(IEditingContextSearchService editingContextSearchService, ILibrarySearchService librarySearchService, IMessageService messageService) {
        this.editingContextSearchService = Objects.requireNonNull(editingContextSearchService);
        this.librarySearchService = Objects.requireNonNull(librarySearchService);
        this.messageService = Objects.requireNonNull(messageService);
    }

    @Override
    @Transactional(readOnly = true)
    public IResult<Void> validate(ProjectZipContent projectZipContent) {
        IResult<Void> result = new Success<>(null);

        var dependenciesEntry = projectZipContent.manifest().get(ProjectZipContent.DEPENDENCIES);
        if (dependenciesEntry instanceof List<?> list) {
            List<String> unknownDependencies = new ArrayList<>();
            List<LibraryId> libraryIds = new ArrayList<>();
            for (Object dependencyEntry : list) {
                if (dependencyEntry instanceof String dependencyEntryString) {
                    Optional<LibraryId> optionalLibraryId = LibraryId.fromString(dependencyEntryString);
                    if (optionalLibraryId.isPresent()) {
                        // Store the libraryIds to load them with a single database access.
                        libraryIds.add(optionalLibraryId.get());
                    } else {
                        // Try to load the dependency as a semantic data dependency
                        if (!this.editingContextSearchService.existsById(dependencyEntryString)) {
                            unknownDependencies.add(dependencyEntryString);
                        }
                    }
                }
            }
            List<LibraryId> loadedLibraryIds = this.librarySearchService.findAllById(libraryIds).stream()
                    .map(Library::getId)
                    .toList();
            libraryIds.removeAll(loadedLibraryIds);
            for (LibraryId remainingLibraryId : libraryIds) {
                unknownDependencies.add(remainingLibraryId.toString());
            }

            if (!unknownDependencies.isEmpty()) {
                this.logger.atWarn()
                        .setMessage("Project zip content validation failed. Unknown dependencies: {}")
                        .addArgument(unknownDependencies)
                        .log();

                result = new Failure<>(this.messageService.unknownDependencies());
            }
        }

        return result;
    }
}
