package com.workmind.tool;

import com.workmind.document.infrastructure.DocumentRepository;
import com.workmind.document.infrastructure.DocumentRepository.IndexedDocument;
import org.springframework.ai.tool.annotation.Tool;

import java.util.List;
import java.util.UUID;

public class DocumentLibraryTools {

    private final UUID organizationId;
    private final DocumentRepository documentRepository;

    public DocumentLibraryTools(UUID organizationId, DocumentRepository documentRepository) {
        this.organizationId = organizationId;
        this.documentRepository = documentRepository;
    }

    @Tool(name = "listIndexedCompanyDocuments",
            description = "List the indexed PDF documents available in the current user's company workspace. "
                    + "Use this only when the user asks which documents are available or requests a document inventory. "
                    + "This tool returns document metadata, not the document contents.")
    public List<IndexedDocument> listIndexedCompanyDocuments() {
        return documentRepository.findIndexedDocuments(organizationId);
    }
}
