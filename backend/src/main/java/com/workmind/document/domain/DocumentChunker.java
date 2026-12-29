package com.workmind.document.domain;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DocumentChunker {

    private static final int CHUNK_SIZE = 1200;
    private static final int OVERLAP = 180;

    public List<String> chunk(String source) {
        if (source == null || source.isBlank()) {
            return List.of();
        }
        String normalized = source.replaceAll("[\\t\\x0B\\f\\r]+", " ")
                .replaceAll(" +", " ").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + CHUNK_SIZE, normalized.length());
            if (end < normalized.length()) {
                int boundary = normalized.lastIndexOf(' ', end);
                if (boundary > start + CHUNK_SIZE / 2) {
                    end = boundary;
                }
            }
            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end >= normalized.length()) {
                break;
            }
            start = Math.max(start + 1, end - OVERLAP);
            while (start < normalized.length() && normalized.charAt(start) == ' ') {
                start++;
            }
        }
        return List.copyOf(chunks);
    }
}
