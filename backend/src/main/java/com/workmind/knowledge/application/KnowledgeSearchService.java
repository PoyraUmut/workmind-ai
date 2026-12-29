package com.workmind.knowledge.application;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class KnowledgeSearchService {

    private final VectorStore vectorStore;

    public KnowledgeSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<KnowledgeSource> searchWithinOrganization(UUID organizationId, String query, int topK) {
        if (organizationId == null || query == null || query.isBlank() || query.length() > 2000) {
            throw new IllegalArgumentException("An organization ID and a query of 1 to 2,000 characters are required.");
        }
        int resultLimit = Math.max(1, Math.min(topK, 10));
        String filter = "organization_id == '" + organizationId + "'";
        return vectorStore.similaritySearch(SearchRequest.builder()
                        .query(query)
                        .topK(resultLimit)
                        .similarityThreshold(0.65)
                        .filterExpression(filter)
                        .build())
                .stream()
                .map(this::toSource)
                .toList();
    }

    private KnowledgeSource toSource(Document document) {
        Object page = document.getMetadata().get("page_number");
        Object filename = document.getMetadata().get("filename");
        Object documentId = document.getMetadata().get("document_id");
        int pageNumber = page instanceof Number number ? number.intValue() : 0;
        return new KnowledgeSource(
                documentId == null ? "" : documentId.toString(),
                filename == null ? "" : filename.toString(),
                pageNumber,
                document.getText()
        );
    }

    public record KnowledgeSource(String documentId, String filename, int pageNumber, String content) {
    }
}
