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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Checks the common package manifest conventions of the frontend npm workspace.
 *
 * @author sbegaudeau
 */
public class FrontendPackageJsonMetadataTests {

    private static final String PACKAGE_JSON = "package.json";

    private static final String DEV_DEPENDENCIES = "devDependencies";

    private static final String PEER_DEPENDENCIES = "peerDependencies";

    private static final List<String> SHARED_METADATA = List.of(
            "/version", "/author", "/license", "/repository/type", "/repository/url", "/publishConfig/registry");

    private static final List<String> BUILD_TOOLS = List.of("@types/react", "prettier", "typescript", "vite");

    private static final Map<String, String> BUILD_SCRIPTS = Map.of(
            "build", "vite build && tsc",
            "format", "prettier --write \"src/**/*.{js,ts,tsx,css}\"",
            "format-lint", "prettier --list-different \"src/**/*.{js,ts,tsx,css}\"");

    private static final Map<String, String> LIBRARY_SCRIPTS = Map.of(
            "build-dev", "vite build --mode 'development' && tsc",
            "publish:local", "yalc push");

    private static final Map<String, String> TEST_SCRIPTS = Map.of(
            "test", "vitest --run --config vite.config.js",
            "coverage", "vitest run --config vite.config.js --coverage");

    @TestFactory
    public List<DynamicTest> frontendPackagesHaveConsistentPackageJsonMetadata() throws IOException {
        var workspace = new FrontendNpmWorkspace();
        var root = workspace.repositoryRoot();
        var mapper = new JsonMapper();
        var rootManifest = mapper.readTree(Files.readString(root.resolve(PACKAGE_JSON)));
        var manifests = new LinkedHashMap<Path, JsonNode>();
        var tests = new ArrayList<DynamicTest>();
        for (var module : workspace.modules(root)) {
            var manifest = mapper.readTree(Files.readString(module.resolve(PACKAGE_JSON)));
            var relativeModule = root.relativize(module);
            manifests.put(relativeModule, manifest);
            tests.add(dynamicTest(relativeModule.toString(), () -> this.assertPackageMetadata(module, manifest, rootManifest)));
        }
        tests.add(dynamicTest("Shared dependency versions", () -> this.assertDependencyVersions(manifests)));
        return tests;
    }

    private void assertPackageMetadata(Path module, JsonNode manifest, JsonNode rootManifest) {
        var name = module.getFileName().toString();
        this.assertText(manifest, "name", "@eclipse-sirius/" + name);
        for (var property : SHARED_METADATA) {
            assertThat(manifest.at(property)).as("package.json property %s", property).isEqualTo(rootManifest.requiredAt(property));
        }

        if (!"sirius-components-tsconfig".equals(name)) {
            this.assertBuildMetadata(manifest);
            if (!"sirius-web".equals(name)) {
                this.assertLibraryMetadata(name, manifest);
            }
        }
    }

    private void assertBuildMetadata(JsonNode manifest) {
        var scripts = manifest.path("scripts");
        this.assertScripts(scripts, BUILD_SCRIPTS);
        if (TEST_SCRIPTS.keySet().stream().anyMatch(scripts::has)) {
            this.assertScripts(scripts, TEST_SCRIPTS);
        }

        var devDependencies = manifest.path(DEV_DEPENDENCIES);
        for (var tool : BUILD_TOOLS) {
            assertThat(devDependencies.path(tool).stringValue()).as("Development dependency %s", tool).isNotBlank();
        }
    }

    private void assertLibraryMetadata(String name, JsonNode manifest) {
        this.assertScripts(manifest.path("scripts"), LIBRARY_SCRIPTS);
        assertThat(manifest.path("files")).as("Published files").isEqualTo(JsonNodeFactory.instance.arrayNode().add("dist"));
        this.assertText(manifest, "types", "./dist/index.d.ts");
        this.assertText(manifest, "module", "./dist/" + name + ".es.js");
        assertThat(manifest.path("main").stringValue()).as("Main entry point").startsWith("./dist/" + name + ".").endsWith(".js");
        var exports = manifest.at("/exports/.");
        assertThat(exports.path("import")).as("ES module export").isEqualTo(manifest.path("module"));
        assertThat(exports.path("require")).as("CommonJS export").isEqualTo(manifest.path("main"));

        var peerDependencies = manifest.path(PEER_DEPENDENCIES);
        var devDependencies = manifest.path(DEV_DEPENDENCIES);
        assertThat(peerDependencies.path("react").stringValue()).as("React peer dependency").isNotBlank();
        peerDependencies.properties().forEach(dependency -> assertThat(devDependencies.path(dependency.getKey()))
                .as("Development version of peer dependency %s", dependency.getKey()).isEqualTo(dependency.getValue()));
    }

    private void assertScripts(JsonNode scripts, Map<String, String> expected) {
        expected.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(script -> this.assertText(scripts, script.getKey(), script.getValue()));
    }

    private void assertText(JsonNode object, String property, String expected) {
        assertThat(object.path(property).stringValue()).as("package.json property %s", property).isEqualTo(expected);
    }

    private void assertDependencyVersions(Map<Path, JsonNode> manifests) {
        var versions = new TreeMap<String, Map<String, String>>();
        manifests.forEach((module, manifest) -> {
            for (var section : List.of("dependencies", DEV_DEPENDENCIES, PEER_DEPENDENCIES)) {
                for (var dependency : manifest.path(section).properties()) {
                    var name = dependency.getKey();
                    var version = dependency.getValue().stringValue();
                    var location = module + " (" + section + ")";
                    assertThat(version).as("Version of %s in %s", name, location).isNotBlank();
                    versions.computeIfAbsent(name, key -> new TreeMap<>()).putIfAbsent(version, location);
                }
            }
        });
        versions.forEach((name, declarations) -> assertThat(declarations).as("Versions of %s and where they are declared", name).hasSize(1));
    }
}
