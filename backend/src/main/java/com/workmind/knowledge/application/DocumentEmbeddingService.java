package com.workmind.knowledge.application;

import com.workmind.document.infrastructure.DocumentRepository.ChunkRecord;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

@Service
public class DocumentEmbeddingService {

    private final VectorStore vectorStore;

    public DocumentEmbeddingService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void index(UUID documentId, UUID organizationId, String filename, List<ChunkRecord> chunks) {
        List<Document> documents = IntStream.range(0, chunks.size())
                .mapToObj(index -> {
                    ChunkRecord chunk = chunks.get(index);
                    Map<String, Object> metadata = Map.of(
                            "document_id", documentId.toString(),
                            "organization_id", organizationId.toString(),
                            "filename", filename,
                            "page_number", chunk.pageNumber(),
                            "chunk_index", index
                    );
                    return new Document(chunk.content(), metadata);
                })
                .toList();
        vectorStore.add(documents);
    }
}
