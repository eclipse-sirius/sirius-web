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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * Checks the Eclipse and Maven Checkstyle configuration of the backend reactor.
 *
 * @author sbegaudeau
 */
public class BackendCheckstyleMetadataTests {

    private static final Path SHARED_CHECKSTYLE_CONFIGURATION =
            Path.of("../../../releng/backend/sirius-components-resources/checkstyle/CheckstyleConfiguration.xml");

    private static final Set<String> MODULES_WITH_OPTIONAL_CHECKSTYLE = Set.of(
            "sirius-components-domain",
            "sirius-components-domain-edit",
            "sirius-components-papaya",
            "sirius-components-papaya-edit",
            "sirius-components-task",
            "sirius-components-task-edit",
            "sirius-components-view-deck",
            "sirius-components-view-deck-edit",
            "sirius-components-view-diagram",
            "sirius-components-view-diagram-edit",
            "sirius-components-view-diagram-customnodes",
            "sirius-components-view-diagram-customnodes-edit",
            "sirius-components-view",
            "sirius-components-view-edit",
            "sirius-components-view-form",
            "sirius-components-view-form-edit",
            "sirius-components-view-gantt",
            "sirius-components-view-gantt-edit",
            "sirius-components-view-table",
            "sirius-components-view-table-edit",
            "sirius-components-view-table-customcells",
            "sirius-components-view-table-customcells-edit",
            "sirius-components-view-tree",
            "sirius-components-view-tree-edit",
            "sirius-components-widget-reference-view",
            "sirius-components-widget-reference-view-edit",
            "sirius-components-widget-table-view",
            "sirius-components-widget-table-view-edit",
            "sirius-web-frontend");

    private static final Set<String> MODULES_WITH_GENERATED_CODE_FILTER = Set.of(
            "sirius-components-view-builder",
            "sirius-components-view-builder-generator");

    private static final String CHECKSTYLE_TEMPLATE = """
            <?xml version="1.0" encoding="UTF-8"?>

            <fileset-config file-format-version="1.2.0" simple-config="true" sync-formatter="false">
              <fileset name="all" enabled="true" check-config-name="Sirius" local="false">
                <file-match-pattern match-pattern="." include-pattern="true"/>
              </fileset>
              <filter name="FilesFromPackage" enabled="true">
            %s\
              </filter>
            </fileset-config>
            """;

    private static final String RESOURCE_FILTERS = """
                <filter-data value="src/main/resources"/>
                <filter-data value="src/test/resources"/>
            """;

    private static final String GENERATED_CODE_FILTER = """
                <filter-data value="src/main/java/org/eclipse/sirius/components/view/builder/generated"/>
            """;

    @TestFactory
    public List<DynamicTest> backendMavenModulesHaveConsistentCheckstyleMetadata() throws IOException, ParserConfigurationException, SAXException {
        var reactor = new BackendMavenReactor();
        return reactor.tests((module, project) -> () -> this.assertCheckstyleMetadata(module, project, reactor.packaging(project)));
    }

    private void assertCheckstyleMetadata(Path module, Element project, String packaging) throws IOException, XPathExpressionException {
        var checkstyle = module.resolve(".checkstyle");
        var moduleName = module.getFileName().toString();
        var isOptional = MODULES_WITH_OPTIONAL_CHECKSTYLE.contains(moduleName);
        if ("pom".equals(packaging) || module.endsWith(BackendMavenReactor.COVERAGE_MODULE)) {
            assertThat(checkstyle).doesNotExist();
        } else if (!isOptional || !Files.notExists(checkstyle)) {
            assertThat(checkstyle).isRegularFile();
            var filters = RESOURCE_FILTERS;
            if (MODULES_WITH_GENERATED_CODE_FILTER.contains(moduleName)) {
                filters = GENERATED_CODE_FILTER;
            }
            assertThat(Files.readString(checkstyle)).as("Contents of %s", checkstyle).isEqualTo(CHECKSTYLE_TEMPLATE.formatted(filters));
            if (!isOptional) {
                this.assertMavenCheckstylePlugin(module, project);
            }
        }
    }

    private void assertMavenCheckstylePlugin(Path module, Element project) throws XPathExpressionException {
        var xpath = XPathFactory.newInstance().newXPath();
        var plugin = xpath.evaluateExpression("""
                build/plugins/plugin[normalize-space(artifactId) = 'maven-checkstyle-plugin']
                    [not(groupId) or normalize-space(groupId) = 'org.apache.maven.plugins']
                """, project, Node.class);
        assertThat(plugin).as("Maven Checkstyle plugin in %s", module).isNotNull();
        assertThat(xpath.evaluate("normalize-space(version)", plugin)).as("Maven Checkstyle plugin version in %s", module).isEqualTo("3.6.0");

        var dependency = xpath.evaluateExpression("""
                dependencies/dependency[normalize-space(groupId) = 'com.puppycrawl.tools']
                    [normalize-space(artifactId) = 'checkstyle']
                """, plugin, Node.class);
        assertThat(dependency).as("com.puppycrawl.tools:checkstyle dependency in %s", module).isNotNull();
        assertThat(xpath.evaluate("normalize-space(version)", dependency)).as("Checkstyle dependency version in %s", module).isEqualTo("13.3.0");

        var configLocation = xpath.evaluate("normalize-space(configuration/configLocation)", plugin);
        assertThat(module.resolve(configLocation).normalize())
                .as("Checkstyle configuration in %s", module)
                .isEqualTo(module.resolve(SHARED_CHECKSTYLE_CONFIGURATION).normalize())
                .isRegularFile();
    }
}
