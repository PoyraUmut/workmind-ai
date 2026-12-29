package com.workmind.document.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
public class DocumentStorage {

    private final Path root;

    public DocumentStorage(@Value("${workmind.documents.storage-location:./data/documents}") String location) {
        this.root = Path.of(location).toAbsolutePath().normalize();
    }

    public String store(UUID id, byte[] content) {
        Path target = root.resolve(id + ".pdf").normalize();
        if (!target.startsWith(root)) {
            throw new IllegalStateException("Invalid document storage target.");
        }
        try {
            Files.createDirectories(root);
            Files.write(target, content);
            return target.toString();
        } catch (IOException exception) {
            throw new IllegalStateException("Document storage is unavailable.", exception);
        }
    }

    public void delete(UUID id) {
        try {
            Files.deleteIfExists(root.resolve(id + ".pdf").normalize());
        } catch (IOException ignored) {
        }
    }
}
