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
import static org.assertj.core.util.Files.contentOf;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Used to validate that application configuration properties are documented.
 *
 * @author ntinsalhi
 */
public class ConfigurationPropertiesDocumentationTests {

    private static final Path DOCUMENTATION = Path.of("doc/content/modules/getting-started/pages/configuration-properties.adoc");

    private static final Path APPLICATION_PROPERTIES = Path.of("packages/sirius-web/backend/sirius-web/src/main/resources/application.properties");

    private static final Pattern SIRIUS_VALUE = Pattern.compile("@Value\\s*\\(\\s*(?:value\\s*=\\s*)?\"\\$\\{(sirius\\.[A-Za-z0-9._-]+)");

    private static final Pattern DOCUMENTED_PROPERTY = Pattern.compile("(?m)^\\* `([A-Za-z][A-Za-z0-9._-]*)`:");

    private static final List<String> IGNORED_DIRECTORIES = List.of("target", "node_modules", "build", "dist");

    @Test
    @DisplayName("Given Sirius @Value properties, when the documentation is checked, then every property is documented")
    public void givenSiriusValuePropertiesWhenTheDocumentationIsCheckedThenEveryPropertyIsDocumented() throws IOException {
        var repositoryRoot = this.repositoryRoot();
        Set<String> properties;
        try (Stream<Path> paths = Files.walk(repositoryRoot.resolve("packages"))) {
            properties = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .filter(path -> !this.isInIgnoredDirectory(path))
                    .map(path -> contentOf(path.toFile(), StandardCharsets.UTF_8))
                    .flatMap(content -> SIRIUS_VALUE.matcher(content).results())
                    .map(result -> result.group(1))
                    .collect(Collectors.toCollection(TreeSet::new));
        }

        assertThat(properties).isNotEmpty();
        assertThat(this.documentedProperties(repositoryRoot)).containsAll(properties);
    }

    @Test
    @DisplayName("Given application.properties, when the documentation is checked, then every configured property is documented")
    public void givenApplicationPropertiesWhenDocumentationIsCheckedThenEveryConfiguredPropertyIsDocumented() throws IOException {
        var repositoryRoot = this.repositoryRoot();
        var applicationProperties = new Properties();
        try (var reader = Files.newBufferedReader(repositoryRoot.resolve(APPLICATION_PROPERTIES))) {
            applicationProperties.load(reader);
        }

        assertThat(applicationProperties).isNotEmpty();
        assertThat(this.documentedProperties(repositoryRoot)).containsAll(applicationProperties.stringPropertyNames());
    }

    private Set<String> documentedProperties(Path repositoryRoot) throws IOException {
        return DOCUMENTED_PROPERTY.matcher(Files.readString(repositoryRoot.resolve(DOCUMENTATION)))
                .results()
                .map(result -> result.group(1))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private boolean isInIgnoredDirectory(Path path) {
        var normalizedPath = path.toString().replace('\\', '/');
        return IGNORED_DIRECTORIES.stream().anyMatch(directory -> normalizedPath.contains("/" + directory + "/"));
    }

    private Path repositoryRoot() {
        var repositoryRoot = Stream.iterate(Path.of("").toAbsolutePath(), Objects::nonNull, Path::getParent)
                .filter(path -> Files.isRegularFile(path.resolve(DOCUMENTATION)))
                .findFirst();
        assertThat(repositoryRoot).isPresent();
        return repositoryRoot.orElseThrow();
    }
}
