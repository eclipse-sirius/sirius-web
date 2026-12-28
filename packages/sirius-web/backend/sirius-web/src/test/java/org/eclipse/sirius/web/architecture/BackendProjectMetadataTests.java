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
package org.eclipse.sirius.web.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.sirius.web.architecture.BackendCheckstyleMetadataTests.MODULES_WITH_OPTIONAL_CHECKSTYLE;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.xml.sax.SAXException;

/**
 * Checks the Eclipse project descriptions of the backend Maven reactor.
 *
 * @author sbegaudeau
 */
public class BackendProjectMetadataTests {

    private static final String CHECKSTYLE_BUILDER = """
            \t\t<buildCommand>
            \t\t\t<name>net.sf.eclipsecs.core.CheckstyleBuilder</name>
            \t\t\t<arguments>
            \t\t\t</arguments>
            \t\t</buildCommand>
            """;

    private static final String CHECKSTYLE_NATURE = "\t\t<nature>net.sf.eclipsecs.core.CheckstyleNature</nature>\n";

    private static final String PROJECT = """
            <?xml version="1.0" encoding="UTF-8"?>
            <projectDescription>
            \t<name>%s</name>
            \t<comment></comment>
            \t<projects>
            \t</projects>
            \t<buildSpec>
            \t\t<buildCommand>
            \t\t\t<name>org.eclipse.jdt.core.javabuilder</name>
            \t\t\t<arguments>
            \t\t\t</arguments>
            \t\t</buildCommand>
            \t\t<buildCommand>
            \t\t\t<name>org.springframework.ide.eclipse.boot.validation.springbootbuilder</name>
            \t\t\t<arguments>
            \t\t\t</arguments>
            \t\t</buildCommand>
            %s\
            \t\t<buildCommand>
            \t\t\t<name>org.eclipse.m2e.core.maven2Builder</name>
            \t\t\t<arguments>
            \t\t\t</arguments>
            \t\t</buildCommand>
            \t</buildSpec>
            \t<natures>
            \t\t<nature>org.eclipse.jdt.core.javanature</nature>
            \t\t<nature>org.eclipse.m2e.core.maven2Nature</nature>
            %s\
            \t</natures>
            </projectDescription>
            """;

    private static final String COVERAGE_PROJECT = """
            <?xml version="1.0" encoding="UTF-8"?>
            <projectDescription>
            \t<name>%s</name>
            \t<comment></comment>
            \t<projects>
            \t</projects>
            \t<buildSpec>
            \t</buildSpec>
            \t<natures>
            \t</natures>
            </projectDescription>
            """;

    @TestFactory
    public List<DynamicTest> backendMavenModulesHaveConsistentProjectMetadata() throws IOException, ParserConfigurationException, SAXException {
        var reactor = new BackendMavenReactor();
        return reactor.tests((module, project) -> () -> this.assertProjectMetadata(module, reactor.packaging(project)));
    }

    private void assertProjectMetadata(Path module, String packaging) throws IOException {
        var project = module.resolve(".project");
        var moduleName = module.getFileName().toString();
        if (module.endsWith(BackendMavenReactor.COVERAGE_MODULE)) {
            this.assertProjectContents(project, COVERAGE_PROJECT.formatted(moduleName), false);
        } else if ("pom".equals(packaging)) {
            assertThat(project).doesNotExist();
        } else {
            var expected = PROJECT.formatted(moduleName, CHECKSTYLE_BUILDER, CHECKSTYLE_NATURE);
            this.assertProjectContents(project, expected, MODULES_WITH_OPTIONAL_CHECKSTYLE.contains(moduleName));
        }
    }

    private void assertProjectContents(Path project, String expected, boolean ignoreCheckstyle) throws IOException {
        assertThat(project).isRegularFile();
        var contents = Files.readString(project);
        var expectedContents = expected;
        if (ignoreCheckstyle) {
            contents = this.withoutCheckstyle(contents);
            expectedContents = this.withoutCheckstyle(expectedContents);
        }
        assertThat(contents).as("Contents of %s", project).isEqualTo(expectedContents);
    }

    private String withoutCheckstyle(String project) {
        return project.replace(CHECKSTYLE_BUILDER, "").replace(CHECKSTYLE_NATURE, "");
    }
}
