package com.workmind.document.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentChunkerTest {

    private final DocumentChunker chunker = new DocumentChunker();

    @Test
    void returnsNoChunksForBlankText() {
        assertThat(chunker.chunk("  ")).isEmpty();
    }

    @Test
    void keepsShortTextInOneChunk() {
        assertThat(chunker.chunk("  Company   policy  ").getFirst()).isEqualTo("Company policy");
    }

    @Test
    void splitsLongTextWithOverlap() {
        String source = "word ".repeat(600);
        var chunks = chunker.chunk(source);

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks.getFirst().length()).isLessThanOrEqualTo(1200);
        assertThat(chunks.get(1)).isNotEmpty();
        assertThat(chunks.get(0)).contains(chunks.get(1).substring(0, 20));
    }
}
