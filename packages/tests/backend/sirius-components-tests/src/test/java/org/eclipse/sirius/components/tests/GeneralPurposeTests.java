/*******************************************************************************
 * Copyright (c) 2019, 2026 Obeo.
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
package org.eclipse.sirius.components.tests;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.text.MatchesPattern.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * General purpose tests of the code.
 *
 * @author sbegaudeau
 */
public class GeneralPurposeTests {

    private static final String UNIX_PATH_SEPARATOR = "/";

    private static final String WINDOWS_PATH_SEPARATOR = "\\";

    private static final String GIT_FOLDER_NAME = ".git";

    private static final String BACKEND_FOLDER_PATH = "packages";

    private static final String FRONTEND_SRC_FOLDER_PATH = "packages";

    private static final String INTEGRATION_TESTS_CYPRESS_SRC_FOLDER_PATH = "integration-tests-cypress/cypress";

    private static final String INTEGRATION_TESTS_PLAYWRIGHT_SRC_FOLDER_PATH = "integration-tests-playwright/playwright";

    private static final String TYPESCRIPT_FILE_EXTENSION = ".ts";

    private static final String TYPESCRIPT_JSX_FILE_EXTENSION = ".tsx";

    private static final String CSS_FILE_EXTENSION = ".css";

    private static final String JAVA_FILE_EXTENSION = "java";

    private static final String PROJECT_FILE_EXTENSION = "project";

    private static final String CLASSPATH_FILE_EXTENSION = "classpath";

    private static final String SUPPRESS_WARNINGS = "@SuppressWarnings";

    private static final String CHECKSTYLE_HIDDEN_FIELD = "@SuppressWarnings(\"checkstyle:HiddenField\")";

    private static final List<String> ALLOWED_CHECKSTYLE_SUPPRESSIONS = List.of(
            "@SuppressWarnings(\"checkstyle:IllegalCatch\")",
            "@SuppressWarnings(\"checkstyle:MultipleStringLiterals\")",
            "@SuppressWarnings(\"checkstyle:JavaNCSS\")",
            "@SuppressWarnings(\"checkstyle:InterfaceIsType\")");

    private static final Map<String, Path> FILE_SPECIFIC_CHECKSTYLE_SUPPRESSIONS = Map.of(
            "@SuppressWarnings(\"checkstyle:illegal.regex.badpractices\")",
            Path.of("packages/sirius-web/backend/sirius-web/src/test/java/org/eclipse/sirius/web/architecture/BackendSettingsMetadataTests.java"),
            "@SuppressWarnings(\"checkstyle:illegal.regex.encoding\")",
            Path.of("packages/sirius-web/backend/sirius-web/src/test/java/org/eclipse/sirius/web/architecture/FrontendViteMetadataTests.java"));

    private static final String NON_NLS = "$NON-NLS-";

    private static final String BUILDER = "Builder";

    private static final String CONTINUE = "continue;";

    private static final String CHECKSTYLE_OFF = "CHECKSTYLE:OFF";

    private static final String ESLINT_DISABLE = "eslint-disable";

    private static final String THROW_NEW = "throw new";

    private static final String DEBUGGER = "debugger";

    private static final String CONSOLE_LOG = "console.log";

    private static final String ALERT = "alert(";

    private static final String CONFIRM = "confirm(";

    private static final String PROMPT = "prompt(";

    private static final String WIDTH_100 = "width: 100%;";

    private static final String HEIGHT_100 = "height: 100%;";

    private static final String ECLIPSE_PDE = "org.eclipse.pde";

    private static final String INVALID_MATERIALUI_IMPORT = "from '@mui/material';";

    private static final String CYPRESS_NO_UNNECESSARY_WAITING = "cypress/no-unnecessary-waiting";

    private static final String GENERATED_NOT = "@generated NOT";

    private static final List<Pattern> COPYRIGHT_HEADER_START = List.of(
            Pattern.compile(Pattern.quote("/*******************************************************************************")),
            Pattern.compile(" \\* Copyright \\(c\\) [0-9]{4}(, [0-9]{4})* (.*)\\.$"),
            Pattern.compile(Pattern.quote(" * This program and the accompanying materials")),
            Pattern.compile(Pattern.quote(" * are made available under the terms of the Eclipse Public License v2.0")),
            Pattern.compile(Pattern.quote(" * which accompanies this distribution, and is available at")),
            Pattern.compile(Pattern.quote(" * https://www.eclipse.org/legal/epl-2.0/")),
            Pattern.compile(Pattern.quote(" *")),
            Pattern.compile(Pattern.quote(" * SPDX-License-Identifier: EPL-2.0")),
            Pattern.compile(Pattern.quote(" *")),
            Pattern.compile(Pattern.quote(" * Contributors:")),
            Pattern.compile(Pattern.quote(" *     Obeo - initial API and implementation")));

    private static final Pattern COPYRIGHT_HEADER_END = Pattern.compile(Pattern.quote(" *******************************************************************************/"));

    private static final List<String> COPYRIGHT_END_WATCHDOGS = List.of("package", "import", "public");

    private static final List<String> GENERATED_MODULE_PATHS = List.of(
            "/sirius-components-domain",
            "/sirius-components-task",
            "/sirius-components-view",
            "/sirius-web-customwidgets",
            "/sirius-components-widget-reference-view",
            "/sirius-components-view-diagram-customnodes",
            "/sirius-components-papaya",
            "/sirius-components-widget-table-view"
    );

    private static final List<String> GENERATED_EDIT_MODULE_PATHS = List.of(
            "/sirius-components-widget-reference-view-edit",
            "/sirius-components-view-gantt-edit",
            "/sirius-components-view-deck-edit",
            "/sirius-components-view-edit",
            "/sirius-components-view-table-edit",
            "/sirius-components-view-table-customcells-edit",
            "/sirius-components-widget-table-view-edit",
            "/sirius-components-view-tree-edit"
    );

    private static final List<String> IGNORED_GENERATED_EDIT_CLASSES_SUFFIX = List.of(
            "ItemProviderAdapterFactory",
            "EditPlugin"
    );

    /**
     * Finds the folder containing the Git repository.
     *
     * @return The root folder
     */
    private File getRootFolder() {
        String path = System.getProperty("user.dir");
        File classpathRoot = new File(path);

        File repositoryRootFolder = classpathRoot;
        while (!new File(repositoryRootFolder, GIT_FOLDER_NAME).exists()) {
            repositoryRootFolder = repositoryRootFolder.getParentFile();
        }

        return repositoryRootFolder;
    }

    /**
     * Finds all the files located under the given source folder path with the given extension.
     *
     * @param sourceFolderPath
     *         The path of the source folder
     * @param includesGeneratedCodePaths
     *         Used to indicate if we want to consider generated code
     * @return The path of the files
     */
    private List<Path> findFilePaths(Path sourceFolderPath, String extension, boolean includesGeneratedCodePaths) {
        List<Path> filesPaths = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(sourceFolderPath)) {
            List<Path> filePaths = paths.filter(Files::isRegularFile)
                    .filter(filePath -> filePath.toFile().getName().endsWith(extension))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/node_modules/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/coverage/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/dist/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/.turbo/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/bin/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/__mocks__/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/static/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/target/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("graphiql"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("graphql-voyager"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/.vscode/"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains(".d.ts"))
                    .filter(filePath -> !filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("/.mvn/wrapper/"))
                    .filter(filePath -> !includesGeneratedCodePaths || GENERATED_MODULE_PATHS.stream()
                            .noneMatch(modulePath -> filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains(modulePath)))
                    .toList();
            filesPaths.addAll(filePaths);
        } catch (IOException exception) {
            fail(exception.getMessage());
        }

        return filesPaths;
    }

    @Test
    public void checkJavaCode() {
        File rootFolder = this.getRootFolder();
        Path backendFolderPath = Paths.get(rootFolder.getAbsolutePath(), BACKEND_FOLDER_PATH);
        List<Path> javaFilePathsWithGenerated = this.findFilePaths(backendFolderPath, JAVA_FILE_EXTENSION, false);
        for (Path javaFilePath : javaFilePathsWithGenerated) {
            if (!javaFilePath.endsWith(GeneralPurposeTests.class.getSimpleName() + "." + JAVA_FILE_EXTENSION)) {
                try {
                    List<String> lines = Files.readAllLines(javaFilePath);
                    if (GENERATED_MODULE_PATHS.stream()
                            .noneMatch(modulePath -> javaFilePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains(modulePath))) {
                        for (int index = 0; index < lines.size(); index++) {
                            String line = lines.get(index);
                            this.testNoSuppressWarnings(index, line, javaFilePath, lines);
                            this.testNoCheckstyleOff(index, line, javaFilePath);
                            this.testNoThrowNewException(index, line, javaFilePath, lines);
                            this.testNoNonNls(index, line, javaFilePath);
                            this.testNoContinue(index, line, javaFilePath);
                        }
                    }
                    if (GENERATED_EDIT_MODULE_PATHS.stream()
                            .anyMatch(modulePath -> javaFilePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains(modulePath))
                            && IGNORED_GENERATED_EDIT_CLASSES_SUFFIX.stream().noneMatch(suffix -> javaFilePath.toString().endsWith(suffix + "." + JAVA_FILE_EXTENSION))) {
                        for (int index = 0; index < lines.size(); index++) {
                            String line = lines.get(index);
                            this.testNoGeneratedNot(index, line, javaFilePath);
                        }
                    }

                    this.testCopyrightHeader(javaFilePath, lines);
                } catch (IOException exception) {
                    fail(exception.getMessage());
                }
            }
        }
    }

    private void testNoGeneratedNot(int index, String line, Path javaFilePath) {
        if (line.contains(GENERATED_NOT)) {
            fail(this.createErrorMessage(GENERATED_NOT, javaFilePath, index));
        }
    }

    private void testCopyrightHeader(Path filePath, List<String> lines) {
        if (!this.isWhiteListed(filePath)) {
            assertTrue(lines.size() >= COPYRIGHT_HEADER_START.size());
            for (int i = 0; i < COPYRIGHT_HEADER_START.size(); i++) {
                assertThat("Invalid copyright header in " + filePath, lines.get(i), matchesPattern(COPYRIGHT_HEADER_START.get(i)));
            }
            int lineNumber = COPYRIGHT_HEADER_START.size();
            var endCopyrightPattern = matchesPattern(COPYRIGHT_HEADER_END);
            while (!endCopyrightPattern.matches(lines.get(lineNumber)) && COPYRIGHT_END_WATCHDOGS.stream().noneMatch(lines.get(lineNumber)::startsWith)) {
                lineNumber++;
            }
            assertThat("Invalid copyright header in " + filePath, lines.get(lineNumber), endCopyrightPattern);
        }
    }

    private boolean isWhiteListed(Path filePath) {
        // @formatter:off
        return filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("src/icons")
                || filePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("GenericTool.tsx");
        // @formatter:on
    }

    private void testNoSuppressWarnings(int index, String line, Path javaFilePath, List<String> lines) {
        if (line.contains(SUPPRESS_WARNINGS)) {
            var allowedPath = FILE_SPECIFIC_CHECKSTYLE_SUPPRESSIONS.get(line.strip());
            boolean isValidUsage = false;
            if (line.contains(CHECKSTYLE_HIDDEN_FIELD)) {
                isValidUsage = true;
                isValidUsage = isValidUsage && lines.size() > index;
                isValidUsage = isValidUsage && lines.get(index + 1).contains(BUILDER);
            } else if (ALLOWED_CHECKSTYLE_SUPPRESSIONS.stream().anyMatch(line::contains)) {
                isValidUsage = true;
            } else if (allowedPath != null) {
                isValidUsage = javaFilePath.endsWith(allowedPath);
            }
            if (!isValidUsage) {
                fail(this.createErrorMessage("@SuppressWarnings", javaFilePath, index));
            }
        }
    }

    private void testNoCheckstyleOff(int index, String line, Path javaFilePath) {
        if (line.contains(CHECKSTYLE_OFF)) {
            fail(this.createErrorMessage("CHECKSTYLE:OFF", javaFilePath, index));
        }
    }

    private void testNoThrowNewException(int index, String line, Path javaFilePath, List<String> lines) {
        var isWhiteListed = javaFilePath.toString().replace(WINDOWS_PATH_SEPARATOR, UNIX_PATH_SEPARATOR).contains("sirius-components-diagrams-tests");
        if (!isWhiteListed && line.contains(THROW_NEW)) {
            var isRecord = lines.stream().anyMatch(l -> l.contains("public record"));
            if (!isRecord) {
                fail(this.createErrorMessage("throw new XXXException", javaFilePath, index));
            }
        }
    }

    private void testNoNonNls(int index, String line, Path javaFilePath) {
        if (line.contains(NON_NLS)) {
            fail(this.createErrorMessage("$NON-NLS-", javaFilePath, index));
        }
    }

    private void testNoContinue(int index, String line, Path javaFilePath) {
        if (line.contains(CONTINUE)) {
            fail(this.createErrorMessage("continue;", javaFilePath, index));
        }
    }

    @Test
    public void checkJavaScriptCode() {
        File rootFolder = this.getRootFolder();
        Path frontendFolderPath = Paths.get(rootFolder.getAbsolutePath(), FRONTEND_SRC_FOLDER_PATH);
        List<Path> typescriptFilePaths = this.findFilePaths(frontendFolderPath, TYPESCRIPT_FILE_EXTENSION, true);
        List<Path> typescriptJsxFilePaths = this.findFilePaths(frontendFolderPath, TYPESCRIPT_JSX_FILE_EXTENSION, true);

        List<Path> filePaths = new ArrayList<>();
        filePaths.addAll(typescriptFilePaths);
        filePaths.addAll(typescriptJsxFilePaths);

        for (Path javascriptFilePath : filePaths) {
            try {
                List<String> lines = Files.readAllLines(javascriptFilePath);
                for (int index = 0; index < lines.size(); index++) {
                    String line = lines.get(index);
                    this.testNoESLintDisable(index, line, javascriptFilePath);
                    this.testNoDebugger(index, line, javascriptFilePath);
                    this.testNoConsoleLog(index, line, javascriptFilePath);
                    this.testNoAlert(index, line, javascriptFilePath);
                    this.testNoConfirm(index, line, javascriptFilePath);
                    this.testNoPrompt(index, line, javascriptFilePath);
                    this.testNoInvalidMaterialUIImport(index, line, javascriptFilePath);
                }
                this.testCopyrightHeader(javascriptFilePath, lines);
            } catch (IOException exception) {
                fail(exception.getMessage());
            }
        }
    }

    @Test
    public void checkIntegrationTestsCode() {
        File rootFolder = this.getRootFolder();
        Path integrationTestsCypressPath = Paths.get(rootFolder.getAbsolutePath(), INTEGRATION_TESTS_CYPRESS_SRC_FOLDER_PATH);
        List<Path> integrationTestCypressTypescriptFilePaths = this.findFilePaths(integrationTestsCypressPath, TYPESCRIPT_FILE_EXTENSION, true);
        Path integrationTestsPlaywrightPath = Paths.get(rootFolder.getAbsolutePath(), INTEGRATION_TESTS_PLAYWRIGHT_SRC_FOLDER_PATH);
        List<Path> integrationTestPlaywrightTypescriptFilePaths = this.findFilePaths(integrationTestsPlaywrightPath, TYPESCRIPT_FILE_EXTENSION, true);

        List<Path> filePaths = new ArrayList<>();
        filePaths.addAll(integrationTestCypressTypescriptFilePaths);
        filePaths.addAll(integrationTestPlaywrightTypescriptFilePaths);

        for (Path javascriptFilePath : filePaths) {
            try {
                List<String> lines = Files.readAllLines(javascriptFilePath);
                for (int index = 0; index < lines.size(); index++) {
                    String line = lines.get(index);
                    this.testNoDebugger(index, line, javascriptFilePath);
                    this.testNoConsoleLog(index, line, javascriptFilePath);
                    this.testNoAlert(index, line, javascriptFilePath);
                    this.testNoConfirm(index, line, javascriptFilePath);
                    this.testNoPrompt(index, line, javascriptFilePath);
                    this.testNoInvalidMaterialUIImport(index, line, javascriptFilePath);
                    this.testNoCypressErrors(index, line, javascriptFilePath);
                }
                this.testCopyrightHeader(javascriptFilePath, lines);
            } catch (IOException exception) {
                fail(exception.getMessage());
            }
        }
    }

    private void testNoESLintDisable(int index, String line, Path javascriptFilePath) {
        if (line.contains(ESLINT_DISABLE)) {
            fail(this.createErrorMessage(ESLINT_DISABLE, javascriptFilePath, index));
        }
    }

    private void testNoDebugger(int index, String line, Path javascriptFilePath) {
        if (line.contains(DEBUGGER)) {
            fail(this.createErrorMessage(DEBUGGER, javascriptFilePath, index));
        }
    }

    private void testNoConsoleLog(int index, String line, Path javascriptFilePath) {
        if (line.contains(CONSOLE_LOG)) {
            fail(this.createErrorMessage(CONSOLE_LOG, javascriptFilePath, index));
        }
    }

    private void testNoAlert(int index, String line, Path javascriptFilePath) {
        if (line.contains(ALERT)) {
            fail(this.createErrorMessage(ALERT, javascriptFilePath, index));
        }
    }

    private void testNoConfirm(int index, String line, Path javascriptFilePath) {
        if (line.contains(CONFIRM)) {
            fail(this.createErrorMessage(CONFIRM, javascriptFilePath, index));
        }
    }

    private void testNoPrompt(int index, String line, Path javascriptFilePath) {
        if (line.contains(PROMPT)) {
            fail(this.createErrorMessage(PROMPT, javascriptFilePath, index));
        }
    }

    private void testNoInvalidMaterialUIImport(int index, String line, Path javascriptFilePath) {
        if (line.contains(INVALID_MATERIALUI_IMPORT)) {
            fail(this.createErrorMessage(INVALID_MATERIALUI_IMPORT, javascriptFilePath, index));
        }
    }

    private void testNoCypressErrors(int index, String line, Path javascriptFilePath) {
        if (line.contains(CYPRESS_NO_UNNECESSARY_WAITING)) {
            fail(this.createErrorMessage(CYPRESS_NO_UNNECESSARY_WAITING, javascriptFilePath, index));
        }
    }

    @Test
    public void checkCSSCode() {
        File rootFolder = this.getRootFolder();
        Path frontendFolderPath = Paths.get(rootFolder.getAbsolutePath(), FRONTEND_SRC_FOLDER_PATH);
        List<Path> cssFilePaths = this.findFilePaths(frontendFolderPath, CSS_FILE_EXTENSION, true);

        for (Path cssFilePath : cssFilePaths) {
            try {
                List<String> lines = Files.readAllLines(cssFilePath);
                this.testCopyrightHeader(cssFilePath, lines);
                for (int index = 0; index < lines.size(); index++) {
                    String line = lines.get(index);
                    this.testHeight100Percent(index, line, cssFilePath);
                    this.testWidth100Percent(index, line, cssFilePath);
                }
            } catch (IOException exception) {
                fail(exception.getMessage());
            }
        }
    }

    /**
     * Test that we are not relying on width: 100%; in our CSS files.
     * <p>
     * In a component based approach, we should rely on layouting a container instead of specifying in the children how
     * they should be layouted in their parents regardless of the layout algorithm used. Use Grid or Flexbox to indicate
     * the layout of the parent but do not start from the children.
     * </p>
     * <p>
     * There are currently a couple of accepted usage such as in our modals but others may be removed. New usages are
     * highly unlikely. We are in the process of removing such usage, not adding new ones.
     * </p>
     *
     * @param index
     *         The number of the line
     * @param line
     *         The line to check
     * @param cssFilePath
     *         The path of the CSS file
     */
    private void testHeight100Percent(int index, String line, Path cssFilePath) {
        // @formatter:off
        var whitelist = Stream.of(
                Path.of("Modal.module.css"),
                Path.of("ToolSection.module.css")
        );
        // @formatter:on
        if (whitelist.filter(cssFilePath::endsWith).findFirst().isEmpty()) {
            if (line.contains(HEIGHT_100)) {
                fail(this.createErrorMessage(HEIGHT_100, cssFilePath, index));
            }
        }
    }

    /**
     * Test that we are not relying on width: 100%; in our CSS files.
     * <p>
     * In a component based approach, we should rely on layouting a container instead of specifying in the children how
     * they should be layouted in their parents regardless of the layout algorithm used. Use Grid or Flexbox to indicate
     * the layout of the parent but do not start from the children.
     * </p>
     * <p>
     * There are currently a couple of accepted usage such as in our modals but others may be removed. New usages are
     * highly unlikely. We are in the process of removing such usage, not adding new ones.
     * </p>
     *
     * @param index
     *         The number of the line
     * @param line
     *         The line to check
     * @param cssFilePath
     *         The path of the CSS file
     */
    private void testWidth100Percent(int index, String line, Path cssFilePath) {
        // @formatter:off
        var whitelist = Stream.of(
                Path.of("Modal.module.css"),
                Path.of("ToolSection.module.css")
        );
        // @formatter:on
        if (whitelist.filter(cssFilePath::endsWith).findFirst().isEmpty()) {
            if (line.contains(WIDTH_100)) {
                fail(this.createErrorMessage(WIDTH_100, cssFilePath, index));
            }
        }
    }

    @Test
    public void checkEclipseConfigCode() {
        File rootFolder = this.getRootFolder();
        Path backendFolderPath = Paths.get(rootFolder.getAbsolutePath(), BACKEND_FOLDER_PATH);

        List<Path> projectFilePaths = this.findFilePaths(backendFolderPath, PROJECT_FILE_EXTENSION, false);
        List<Path> classpathFilePaths = this.findFilePaths(backendFolderPath, CLASSPATH_FILE_EXTENSION, false);

        List<Path> eclipseConfigFilesPaths = new ArrayList<>();
        eclipseConfigFilesPaths.addAll(projectFilePaths);
        eclipseConfigFilesPaths.addAll(classpathFilePaths);

        for (Path eclipseConfigFilesPath : eclipseConfigFilesPaths) {
            try {
                List<String> lines = Files.readAllLines(eclipseConfigFilesPath);
                for (int index = 0; index < lines.size(); index++) {
                    String line = lines.get(index);
                    this.testNoEclipsePDE(index, line, eclipseConfigFilesPath);
                }
            } catch (IOException exception) {
                fail(exception.getMessage());
            }
        }
    }

    private void testNoEclipsePDE(int index, String line, Path eclipseConfigFilesPath) {
        if (line.contains(ECLIPSE_PDE)) {
            fail(this.createErrorMessage(ECLIPSE_PDE, eclipseConfigFilesPath, index));
        }
    }

    private String createErrorMessage(String pattern, Path path, int lineNumber) {
        return "Invalid use of " + pattern + " in " + path.toString() + " line " + lineNumber;
    }
}
