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
package org.eclipse.sirius.web.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.eclipse.sirius.web.AbstractIntegrationTests;
import org.eclipse.sirius.web.data.TestIdentifiers;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.RepresentationMetadata;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.events.RepresentationContentUpdatedEvent;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.events.RepresentationMetadataUpdatedEvent;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationContentSearchService;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationContentUpdateService;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationMetadataSearchService;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationMetadataUpdateService;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.Document;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.SemanticData;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.SemanticDataDomain;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.events.SemanticDataUpdatedEvent;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.services.api.ISemanticDataSearchService;
import org.eclipse.sirius.web.domain.boundedcontexts.semanticdata.services.api.ISemanticDataUpdateService;
import org.eclipse.sirius.web.projects.domain.Project;
import org.eclipse.sirius.web.projects.domain.events.ProjectNameUpdatedEvent;
import org.eclipse.sirius.web.projects.domain.services.api.IProjectSearchService;
import org.eclipse.sirius.web.projects.domain.services.api.IProjectUpdateService;
import org.eclipse.sirius.web.projects.semanticdata.domain.services.api.IProjectSemanticDataSearchService;
import org.eclipse.sirius.web.services.api.IDomainEventCollector;
import org.eclipse.sirius.web.tests.data.GivenSiriusWebServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for domain events publication.
 *
 * @author pcdavid
 */
@Transactional
@SuppressWarnings("checkstyle:MultipleStringLiterals")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DomainEventsTest extends AbstractIntegrationTests {

    @Autowired
    private IDomainEventCollector domainEventCollector;

    @Autowired
    private IProjectSearchService projectSearchService;

    @Autowired
    private IProjectUpdateService projectUpdateService;

    @Autowired
    private ISemanticDataSearchService semanticDataSearchService;

    @Autowired
    private IProjectSemanticDataSearchService projectSemanticDataSearchService;

    @Autowired
    private ISemanticDataUpdateService semanticDataUpdateService;

    @Autowired
    private IRepresentationContentSearchService representationContentSearchService;

    @Autowired
    private IRepresentationContentUpdateService representationContentUpdateService;

    @Autowired
    private IRepresentationMetadataSearchService representationMetadataSearchService;

    @Autowired
    private IRepresentationMetadataUpdateService representationMetadataUpdateService;

    @BeforeEach
    public void beforeEach() {
        this.domainEventCollector.clear();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a project, when its name changes, then a project name updated event is published")
    public void givenAProjectWhenItsNameChangesThenAProjectNameUpdatedEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();

        var sampleProject = this.projectSearchService.findById(TestIdentifiers.ECORE_SAMPLE_PROJECT).get();
        var sampleProjectPreviousName = sampleProject.getName();

        var newProjectName = "renamed project";
        this.projectUpdateService.renameProject(null, TestIdentifiers.ECORE_SAMPLE_PROJECT, newProjectName);
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).hasSize(1);
        var event = this.domainEventCollector.getDomainEvents().get(0);
        assertThat(event instanceof ProjectNameUpdatedEvent projectNameUpdateEvent
                && projectNameUpdateEvent.project().getName().equals(newProjectName)
                && projectNameUpdateEvent.previousName().equals(sampleProjectPreviousName)).isTrue();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a project, when its name stays the same, then no domain event is published")
    public void givenAProjectWhenItsNameStaysTheSameThenNoDomainEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();

        var sampleProject = this.projectSearchService.findById(TestIdentifiers.ECORE_SAMPLE_PROJECT).get();
        this.projectUpdateService.renameProject(null, TestIdentifiers.ECORE_SAMPLE_PROJECT, sampleProject.getName());
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
    }


    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a document, when its name changes, then a semantic data updated event is published")
    public void givenADocumentWhenItsNameChangesThenASemanticDataUpdatedEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
        AggregateReference<Project, String> projectId = AggregateReference.to(TestIdentifiers.ECORE_SAMPLE_PROJECT);

        var optionalProjectSemanticData = this.projectSemanticDataSearchService.findByProjectId(projectId);
        assertThat(optionalProjectSemanticData).isPresent();

        var projectSemanticData = optionalProjectSemanticData.get();

        var optionalSemanticData = this.semanticDataSearchService.findById(projectSemanticData.getSemanticData().getId());
        assertThat(optionalSemanticData).isPresent();

        var semanticData = optionalSemanticData.get();

        var optionalDocument = semanticData.getDocuments().stream().filter(doc -> doc.getId().equals(TestIdentifiers.ECORE_SAMPLE_DOCUMENT)).findFirst();
        assertThat(optionalDocument).isPresent();
        var originalDocument = optionalDocument.get();

        var newDocumentName = "renamed document";
        var updatedDocument = Document.newDocument(originalDocument.getId()).name(newDocumentName).content(originalDocument.getContent()).build();
        this.semanticDataUpdateService.updateDocuments(null, projectSemanticData.getSemanticData(), Set.of(updatedDocument), semanticData.getDomains().stream().map(SemanticDataDomain::uri).collect(Collectors.toSet()));
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).hasSize(1);
        var event = this.domainEventCollector.getDomainEvents().get(0);
        assertThat(event instanceof SemanticDataUpdatedEvent semanticDataUpdateEvent && semanticDataUpdateEvent.semanticData().getDocuments().iterator().next().getName().equals(newDocumentName)).isTrue();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a document, when its name and content stay the same, then no domain event is published")
    public void givenADocumentWhenItsNameAndContentStayTheSameThenNoDomainEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
        AggregateReference<Project, String> projectId = AggregateReference.to(TestIdentifiers.ECORE_SAMPLE_PROJECT);

        var optionalProjectSemanticData = this.projectSemanticDataSearchService.findByProjectId(projectId);
        assertThat(optionalProjectSemanticData).isPresent();

        var projectSemanticData = optionalProjectSemanticData.get();

        var optionalSemanticData = this.semanticDataSearchService.findById(projectSemanticData.getSemanticData().getId());
        assertThat(optionalSemanticData).isPresent();

        var semanticData = optionalSemanticData.get();

        var optionalDocument = semanticData.getDocuments().stream().filter(doc -> doc.getId().equals(TestIdentifiers.ECORE_SAMPLE_DOCUMENT)).findFirst();
        assertThat(optionalDocument).isPresent();
        var originalDocument = optionalDocument.get();

        var newDocumentName = originalDocument.getName();
        // Identical to the original except for the timestamps
        var updatedDocument = Document.newDocument(originalDocument.getId()).name(newDocumentName).content(originalDocument.getContent()).build();
        this.semanticDataUpdateService.updateDocuments(null, projectSemanticData.getSemanticData(), Set.of(updatedDocument), semanticData.getDomains().stream().map(SemanticDataDomain::uri).collect(Collectors.toSet()));
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a document, when its content changes, then a semantic data updated event is published")
    public void givenADocumentWhenItsContentChangesThenASemanticDataUpdatedEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
        AggregateReference<Project, String> projectId = AggregateReference.to(TestIdentifiers.ECORE_SAMPLE_PROJECT);

        var optionalProjectSemanticData = this.projectSemanticDataSearchService.findByProjectId(projectId);
        assertThat(optionalProjectSemanticData).isPresent();

        var projectSemanticData = optionalProjectSemanticData.get();

        var optionalSemanticData = this.semanticDataSearchService.findById(projectSemanticData.getSemanticData().getId());
        assertThat(optionalSemanticData).isPresent();

        var semanticData = optionalSemanticData.get();

        var optionalDocument = semanticData.getDocuments().stream().filter(doc -> doc.getId().equals(TestIdentifiers.ECORE_SAMPLE_DOCUMENT)).findFirst();
        assertThat(optionalDocument).isPresent();
        var originalDocument = optionalDocument.get();

        var originalContent = originalDocument.getContent();
        var newContent = originalContent + "modified";
        var updatedDocument = Document.newDocument(originalDocument.getId()).name(originalDocument.getName()).content(newContent).build();
        this.semanticDataUpdateService.updateDocuments(null, projectSemanticData.getSemanticData(), Set.of(updatedDocument), semanticData.getDomains().stream().map(SemanticDataDomain::uri).collect(Collectors.toSet()));
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).hasSize(1);
        var event = this.domainEventCollector.getDomainEvents().get(0);
        assertThat(event instanceof SemanticDataUpdatedEvent semanticDataUpdateEvent && semanticDataUpdateEvent.semanticData().getDocuments().iterator().next().getContent().equals(newContent)).isTrue();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a representation, when its content changes, then a representation content updated event is published")
    public void givenARepresentationWhenItsContentChangesThenARepresentationContentUpdatedEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();

        var semanticData = AggregateReference.<SemanticData, UUID>to(UUID.fromString(TestIdentifiers.ECORE_SAMPLE_EDITING_CONTEXT_ID));
        var representationMetadata = AggregateReference.<RepresentationMetadata, UUID>to(TestIdentifiers.EPACKAGE_PORTAL_REPRESENTATION);

        var optionalRepresentationContent = this.representationContentSearchService.findContentById(semanticData, representationMetadata);
        assertThat(optionalRepresentationContent).isPresent();

        var representationContent = optionalRepresentationContent.get();

        var originalContent = representationContent.getContent();
        var newContent = originalContent + "modified";

        this.representationContentUpdateService.updateContentByRepresentationId(null, semanticData, representationMetadata, newContent);
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).hasSize(1);
        var event = this.domainEventCollector.getDomainEvents().get(0);
        assertThat(event instanceof RepresentationContentUpdatedEvent representationDataContentUpdateEvent && representationDataContentUpdateEvent.representationContent().getContent().equals(newContent)).isTrue();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given a representation, when its content stays the same, then no domain event is published")
    public void givenARepresentationWhenItsContentStaysTheSameThenNoDomainEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();

        var semanticData = AggregateReference.<SemanticData, UUID>to(UUID.fromString(TestIdentifiers.ECORE_SAMPLE_EDITING_CONTEXT_ID));
        var representationMetadata = AggregateReference.<RepresentationMetadata, UUID>to(TestIdentifiers.EPACKAGE_PORTAL_REPRESENTATION);

        var optionalRepresentationContent = this.representationContentSearchService.findContentById(semanticData, representationMetadata);
        assertThat(optionalRepresentationContent).isPresent();

        var representationContent = optionalRepresentationContent.get();

        var newContent = representationContent.getContent();
        this.representationContentUpdateService.updateContentByRepresentationId(null, semanticData, representationMetadata, newContent);
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();
    }

    @Test
    @GivenSiriusWebServer
    @DisplayName("Given representation metadata, when its target object ID changes, then a representation metadata updated event is published")
    public void givenRepresentationMetadataWhenItsTargetObjectIDChangesThenARepresentationMetadataUpdatedEventIsPublished() {
        assertThat(this.domainEventCollector.getDomainEvents()).isEmpty();

        var semanticData = AggregateReference.<SemanticData, UUID> to(UUID.fromString(TestIdentifiers.ECORE_SAMPLE_EDITING_CONTEXT_ID));

        var optionalMetadata = this.representationMetadataSearchService.findMetadataById(semanticData, TestIdentifiers.EPACKAGE_PORTAL_REPRESENTATION);
        assertTrue(optionalMetadata.isPresent());
        assertEquals(TestIdentifiers.EPACKAGE_OBJECT.toString(), optionalMetadata.get().getTargetObjectId());

        var newTargetObjectId = TestIdentifiers.ECLASS_OBJECT.toString();
        this.representationMetadataUpdateService.updateTargetObjectId(null, semanticData, TestIdentifiers.EPACKAGE_PORTAL_REPRESENTATION, newTargetObjectId);
        TestTransaction.flagForCommit();
        TestTransaction.end();

        assertThat(this.domainEventCollector.getDomainEvents()).hasSize(1);
        var event = this.domainEventCollector.getDomainEvents().get(0);
        assertThat(event instanceof RepresentationMetadataUpdatedEvent representationMetadataUpdatedEvent && newTargetObjectId.equals(representationMetadataUpdatedEvent.representationMetadata().getTargetObjectId())).isTrue();

        optionalMetadata = this.representationMetadataSearchService.findMetadataById(semanticData, TestIdentifiers.EPACKAGE_PORTAL_REPRESENTATION);
        assertTrue(optionalMetadata.isPresent());
        assertEquals(TestIdentifiers.ECLASS_OBJECT.toString(), optionalMetadata.get().getTargetObjectId());
    }
}
