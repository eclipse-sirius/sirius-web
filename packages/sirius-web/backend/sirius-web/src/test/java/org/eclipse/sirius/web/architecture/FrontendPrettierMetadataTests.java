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

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Checks the Prettier configuration of the frontend npm workspace packages.
 *
 * @author sbegaudeau
 */
public class FrontendPrettierMetadataTests {

    private static final String PRETTIER_CONFIGURATION = """
            {
              "printWidth": 120,
              "singleQuote": true,
              "bracketSameLine": true,
              "useTabs": false,
              "tabWidth": 2,
              "semi": true,
              "trailingComma": "es5",
              "overrides": [
                {
                  "files": "*.js",
                  "options": {
                    "parser": "babel"
                  }
                },
                {
                  "files": "*.css",
                  "options": {
                    "parser": "css"
                  }
                }
              ]
            }
            """;

    @TestFactory
    public List<DynamicTest> frontendPackagesHaveConsistentPrettierMetadata() throws IOException {
        return new FrontendNpmWorkspace().tests(module -> () -> this.assertPrettierMetadata(module));
    }

    private void assertPrettierMetadata(Path module) throws IOException {
        var configuration = module.resolve(".prettierrc");
        assertThat(configuration).isRegularFile();
        assertThat(Files.readString(configuration)).as("Contents of %s", configuration).isEqualTo(PRETTIER_CONFIGURATION);
    }
}
