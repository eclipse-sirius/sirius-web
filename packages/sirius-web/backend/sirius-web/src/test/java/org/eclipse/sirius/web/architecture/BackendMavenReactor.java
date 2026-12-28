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
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.function.Executable;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

/**
 * Discovers Maven projects for backend metadata tests.
 *
 * @author sbegaudeau
 */
public class BackendMavenReactor {

    public static final Path COVERAGE_MODULE = Path.of("releng/backend/sirius-components-test-coverage");

    private static final Path REACTOR_POM = Path.of("packages/pom.xml");

    public List<DynamicTest> tests(BiFunction<Path, Element, Executable> check) throws IOException, ParserConfigurationException, SAXException {
        var reactorPom = Stream.iterate(Path.of("").toAbsolutePath(), Objects::nonNull, Path::getParent)
                .map(path -> path.resolve(REACTOR_POM))
                .filter(Files::isRegularFile)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Cannot locate " + REACTOR_POM));

        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");

        var tests = new ArrayList<DynamicTest>();
        this.collectModuleTests(reactorPom, reactorPom.getParent().getParent(), factory.newDocumentBuilder(), check, tests);
        assertThat(tests).hasSizeGreaterThan(1);
        return tests;
    }

    public String packaging(Element project) {
        return this.childElements(project, "packaging").findFirst().map(Element::getTextContent).orElse("jar").strip();
    }

    private void collectModuleTests(Path pom, Path repositoryRoot, DocumentBuilder parser,
            BiFunction<Path, Element, Executable> check, List<DynamicTest> tests) throws IOException, SAXException {
        var project = parser.parse(pom.toFile()).getDocumentElement();
        var module = pom.getParent();
        tests.add(dynamicTest(repositoryRoot.relativize(module).toString(), check.apply(module, project)));

        for (var modules : this.childElements(project, "modules").toList()) {
            for (var entry : this.childElements(modules, "module").toList()) {
                var child = module.resolve(entry.getTextContent().strip()).normalize();
                if (Files.isDirectory(child)) {
                    child = child.resolve("pom.xml");
                }
                this.collectModuleTests(child, repositoryRoot, parser, check, tests);
            }
        }
    }

    private Stream<Element> childElements(Element element, String name) {
        return Stream.iterate(element.getFirstChild(), Objects::nonNull, node -> node.getNextSibling())
                .filter(Element.class::isInstance)
                .map(Element.class::cast)
                .filter(child -> name.equals(child.getTagName()));
    }
}
