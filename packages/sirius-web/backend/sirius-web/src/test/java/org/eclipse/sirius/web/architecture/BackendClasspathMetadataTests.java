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

import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.xml.sax.SAXException;

/**
 * Checks the Eclipse classpath metadata of the backend Maven reactor.
 *
 * @author sbegaudeau
 */
public class BackendClasspathMetadataTests {

    private static final String CLASSPATH = """
            <?xml version="1.0" encoding="UTF-8"?>
            <classpath>
            \t<classpathentry kind="src" output="target/classes" path="src/main/java">
            \t\t<attributes>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry excluding="**" kind="src" output="target/classes" path="src/main/resources">
            \t\t<attributes>
            \t\t\t<attribute name="ignore_optional_problems" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="src" output="target/test-classes" path="src/test/java">
            \t\t<attributes>
            \t\t\t<attribute name="test" value="true"/>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry excluding="**" kind="src" output="target/test-classes" path="src/test/resources">
            \t\t<attributes>
            \t\t\t<attribute name="ignore_optional_problems" value="true"/>
            \t\t\t<attribute name="test" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="con" path="org.eclipse.jdt.launching.JRE_CONTAINER/org.eclipse.jdt.internal.debug.ui.launcher.StandardVMType/JavaSE-21">
            \t\t<attributes>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="con" path="org.eclipse.m2e.MAVEN2_CLASSPATH_CONTAINER">
            \t\t<attributes>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="src" path="target/generated-sources/annotations">
            \t\t<attributes>
            \t\t\t<attribute name="ignore_optional_problems" value="true"/>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t\t<attribute name="m2e-apt" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="src" output="target/test-classes" path="target/generated-test-sources/test-annotations">
            \t\t<attributes>
            \t\t\t<attribute name="ignore_optional_problems" value="true"/>
            \t\t\t<attribute name="test" value="true"/>
            \t\t\t<attribute name="optional" value="true"/>
            \t\t\t<attribute name="maven.pomderived" value="true"/>
            \t\t\t<attribute name="m2e-apt" value="true"/>
            \t\t</attributes>
            \t</classpathentry>
            \t<classpathentry kind="output" path="target/classes"/>
            </classpath>
            """;

    @TestFactory
    public List<DynamicTest> backendMavenModulesHaveConsistentClasspathMetadata() throws IOException, ParserConfigurationException, SAXException {
        var reactor = new BackendMavenReactor();
        return reactor.tests((module, project) -> () -> this.assertClasspathMetadata(module, reactor.packaging(project)));
    }

    private void assertClasspathMetadata(Path module, String packaging) throws IOException {
        var classpath = module.resolve(".classpath");
        if ("pom".equals(packaging) || module.endsWith(BackendMavenReactor.COVERAGE_MODULE)) {
            assertThat(classpath).doesNotExist();
        } else {
            assertThat(classpath).isRegularFile();
            assertThat(Files.readString(classpath)).as("Contents of %s", classpath).isEqualTo(CLASSPATH);
        }
    }
}
