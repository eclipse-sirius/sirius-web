/*******************************************************************************
 * Copyright (c) 2024, 2027 Obeo.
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
package org.eclipse.sirius.web.projects.domain.services;

import java.util.List;
import java.util.Objects;

import org.eclipse.sirius.components.events.ICause;
import org.eclipse.sirius.web.core.domain.results.Failure;
import org.eclipse.sirius.web.core.domain.results.IResult;
import org.eclipse.sirius.web.core.domain.results.Success;
import org.eclipse.sirius.web.projects.domain.Project;
import org.eclipse.sirius.web.projects.domain.messages.api.IProjectsDomainMessageService;
import org.eclipse.sirius.web.projects.domain.repositories.IProjectRepository;
import org.eclipse.sirius.web.projects.domain.services.api.IProjectCreationService;
import org.eclipse.sirius.web.projects.domain.services.api.IProjectNameValidator;
import org.springframework.stereotype.Service;

/**
 * Used to create new projects.
 *
 * @author sbegaudeau
 */
@Service
public class ProjectCreationService implements IProjectCreationService {

    private final IProjectRepository projectRepository;

    private final IProjectNameValidator projectNameValidator;

    private final IProjectsDomainMessageService messageService;

    public ProjectCreationService(IProjectRepository projectRepository, IProjectNameValidator projectNameValidator, IProjectsDomainMessageService messageService) {
        this.projectRepository = Objects.requireNonNull(projectRepository);
        this.projectNameValidator = Objects.requireNonNull(projectNameValidator);
        this.messageService = Objects.requireNonNull(messageService);
    }

    @Override
    public IResult<Project> createProject(ICause cause, String name, List<String> natures) {
        IResult<Project> result = null;

        var projectName = this.projectNameValidator.sanitize(name);
        if (!this.projectNameValidator.isValid(projectName)) {
            result = new Failure<>(this.messageService.invalidName());
        } else {
            var project = Project.newProject()
                    .name(name)
                    .natures(natures)
                    .build(cause);
            this.projectRepository.save(project);

            result = new Success<>(project);
        }

        return result;
    }
}
