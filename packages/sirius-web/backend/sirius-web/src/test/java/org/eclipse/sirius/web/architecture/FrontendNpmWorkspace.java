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
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.function.Executable;

/**
 * Discovers frontend npm workspace packages for metadata tests.
 *
 * @author sbegaudeau
 */
public class FrontendNpmWorkspace {

    private static final String PACKAGE_MANIFEST = "package.json";

    private static final String PACKAGES_DIRECTORY = "packages";

    public List<DynamicTest> tests(Function<Path, Executable> check) throws IOException {
        var root = this.repositoryRoot();
        var packagesDirectory = root.resolve(PACKAGES_DIRECTORY);
        return this.modules(root).stream()
                .map(module -> dynamicTest(packagesDirectory.relativize(module).toString(), check.apply(module)))
                .toList();
    }

    public Path repositoryRoot() {
        return Stream.iterate(Path.of("").toAbsolutePath(), Objects::nonNull, Path::getParent)
                .filter(path -> Files.isRegularFile(path.resolve(PACKAGE_MANIFEST)))
                .filter(path -> Files.isDirectory(path.resolve(PACKAGES_DIRECTORY)))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Cannot locate the frontend npm workspace"));
    }

    public List<Path> modules(Path repositoryRoot) throws IOException {
        var packagesDirectory = repositoryRoot.resolve(PACKAGES_DIRECTORY);
        // The root package.json declares ./packages/*/frontend/* as the npm workspace.
        var workspaceManifest = packagesDirectory.getFileSystem().getPathMatcher("glob:*/frontend/*/" + PACKAGE_MANIFEST);
        try (var manifests = Files.find(packagesDirectory, 4,
                (path, attributes) -> attributes.isRegularFile() && workspaceManifest.matches(packagesDirectory.relativize(path)))) {
            var modules = manifests.map(Path::getParent).sorted().toList();
            assertThat(modules).as("Frontend npm workspace packages").isNotEmpty();
            return modules;
        }
    }
}
