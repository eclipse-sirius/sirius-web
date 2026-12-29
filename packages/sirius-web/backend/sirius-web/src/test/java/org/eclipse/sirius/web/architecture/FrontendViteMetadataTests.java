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
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Checks the Vite configuration of the frontend npm workspace packages.
 *
 * @author sbegaudeau
 */
@SuppressWarnings("checkstyle:illegal.regex.encoding")
public class FrontendViteMetadataTests {

    private static final Set<String> LIBRARIES_WITHOUT_VITEST_CONFIGURATION = Set.of(
            "sirius-components-charts", "sirius-components-selection", "sirius-components-tables", "sirius-components-validation");

    private static final Pattern LEADING_COMMENT = Pattern.compile("\\A/\\*.*?\\*/\\s*", Pattern.DOTALL);

    private static final String LIBRARY_CONFIGURATION = """
            import react from '@vitejs/plugin-react';
            import { createRequire } from 'node:module';
            import path from 'node:path';
            import { defineConfig } from 'vite';

            const require = createRequire(import.meta.url);
            const { peerDependencies = {} } = require('./package.json');
            const isExternal = (id) => Object.keys(peerDependencies).some((dependency) => id === dependency || id.startsWith(`${dependency}/`));

            export default defineConfig({
              plugins: [react()],
              build: {
                minify: false,
                lib: {
                  name: '%1$s',
                  entry: path.resolve(__dirname, 'src/index.ts'),
                  formats: ['es', 'cjs'],
                  fileName: (format) => `%1$s.${format}.js`,
                },
                rollupOptions: {
                  external: isExternal,
                },
              },
            %2$s\
            });
            """;

    private static final String VITEST_CONFIGURATION = """
              test: {
                environment: 'jsdom',
                coverage: {
                  reporter: ['text', 'html'],
                },
            %s\
              },
            """;

    private static final String APPLICATION_CONFIGURATION = """
            import react from '@vitejs/plugin-react';
            import { defineConfig, loadEnv } from 'vite';

            export default defineConfig(({ mode }) => ({
              plugins: [react()],
              build: {
                minify: mode !== 'development',
              },
              test: {
                environment: 'jsdom',
                coverage: {
                  reporter: ['text', 'html'],
                },
              },
              //We define the process.env to avoid 'Uncaught ReferenceError: process is not defined'.
              //Dependencies (such as react-trello) might expect environment variables to be defined (REDUX_LOGGING in this case).
              define: {
                'process.env': { ...process.env, ...loadEnv(mode, process.cwd()) },
              },
            }));
            """;

    @TestFactory
    public List<DynamicTest> frontendPackagesHaveConsistentViteMetadata() throws IOException {
        return new FrontendNpmWorkspace().tests(module -> () -> this.assertViteMetadata(module));
    }

    private void assertViteMetadata(Path module) throws IOException {
        var config = module.resolve("vite.config.js");
        var moduleName = module.getFileName().toString();
        if ("sirius-components-tsconfig".equals(moduleName)) {
            assertThat(config).doesNotExist();
        } else {
            assertThat(config).isRegularFile();
            var expected = APPLICATION_CONFIGURATION;
            if (!"sirius-web".equals(moduleName)) {
                expected = LIBRARY_CONFIGURATION.formatted(moduleName, this.vitestConfiguration(module, moduleName));
            }
            assertThat(this.normalizeConfiguration(Files.readString(config)))
                    .as("Vite configuration in %s", config)
                    .isEqualTo(this.normalizeConfiguration(expected));
        }
    }

    private String vitestConfiguration(Path module, String moduleName) {
        if (LIBRARIES_WITHOUT_VITEST_CONFIGURATION.contains(moduleName)) {
            return "";
        }

        var setup = "";
        if (Files.isRegularFile(module.resolve("vitestSetup.js"))) {
            setup = "    setupFiles: ['vitestSetup.js'],\n";
        }
        return VITEST_CONFIGURATION.formatted(setup);
    }

    private String normalizeConfiguration(String configuration) {
        var withoutIndentation = LEADING_COMMENT.matcher(configuration).replaceFirst("").lines()
                .map(String::stripLeading)
                .collect(Collectors.joining("\n"));

        // Libraries use equivalent object and callback forms of defineConfig.
        return withoutIndentation
                .replace("(id) =>\nObject.keys(peerDependencies)", "(id) => Object.keys(peerDependencies)")
                .replace("export default defineConfig(() => {\nconst configuration = {", "export default defineConfig({")
                .replace("export default defineConfig(({ mode }) => {\nconst configuration = {", "export default defineConfig({")
                .replace("};\nreturn configuration;\n});", "});");
    }
}
