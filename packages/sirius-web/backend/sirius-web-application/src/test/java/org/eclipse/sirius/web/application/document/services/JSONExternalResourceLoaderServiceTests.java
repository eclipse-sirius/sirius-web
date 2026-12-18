/*******************************************************************************
 * Copyright (c) 2026 Eclipse Sirius contributors.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *     OpenAI Codex - JSON detection tests
 *******************************************************************************/
package org.eclipse.sirius.web.application.document.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Test;

/**
 * Tests JSON resource detection.
 *
 * @author OpenAI Codex
 */
public class JSONExternalResourceLoaderServiceTests {

    private final JSONExternalResourceLoaderService service = new JSONExternalResourceLoaderService(List.of());

    @Test
    public void identifiesJsonAndPreservesExistingDetectionRules() {
        assertThat(this.canHandle("{}")).isTrue();
        assertThat(this.canHandle("{\n\"name\":\"value\"\n}")).isTrue();
        assertThat(this.canHandle("")).isFalse();
        assertThat(this.canHandle("<?xml version=\"1.0\"?>")).isFalse();
        assertThat(this.canHandle(" []")).isFalse();
        assertThat(this.canHandle(" {}")).isFalse();
    }

    @Test
    public void readsOnlyOneByteForLongSingleLineJson() {
        var stream = new CountingInputStream();

        assertThat(this.service.canHandle(stream, URI.createURI("test.json"), null)).isTrue();
        assertThat(stream.readCount).isEqualTo(1);
        assertThat(stream.closed).isTrue();
    }

    private boolean canHandle(String content) {
        var stream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
        return this.service.canHandle(stream, URI.createURI("test.json"), null);
    }

    /**
     * A long input stream that records reads and closure.
     *
     * @author OpenAI Codex
     */
    private static final class CountingInputStream extends InputStream {

        private int readCount;

        private boolean closed;

        @Override
        public int read() {
            this.readCount++;
            int value = -1;
            if (this.readCount == 1) {
                value = '{';
            } else if (this.readCount <= 1_000_000) {
                value = 'a';
            }
            return value;
        }

        @Override
        public void close() {
            this.closed = true;
        }
    }
}
