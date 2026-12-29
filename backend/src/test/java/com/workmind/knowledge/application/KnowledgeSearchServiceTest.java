package com.workmind.knowledge.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class KnowledgeSearchServiceTest {

    @Mock
    private VectorStore vectorStore;

    @Test
    void filtersRetrievalByOrganizationAndMapsSourceMetadata() {
        UUID organizationId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        Document document = new Document("Annual leave is 20 days.", Map.of(
                "document_id", documentId.toString(),
                "organization_id", organizationId.toString(),
                "filename", "leave-policy.pdf",
                "page_number", 3
        ));
        given(vectorStore.similaritySearch(any(SearchRequest.class))).willReturn(List.of(document));
        KnowledgeSearchService service = new KnowledgeSearchService(vectorStore);

        List<KnowledgeSearchService.KnowledgeSource> results =
                service.searchWithinOrganization(organizationId, "annual leave", 100);

        ArgumentCaptor<SearchRequest> requestCaptor = ArgumentCaptor.forClass(SearchRequest.class);
        verify(vectorStore).similaritySearch(requestCaptor.capture());
        SearchRequest request = requestCaptor.getValue();
        assertThat(request.getQuery()).isEqualTo("annual leave");
        assertThat(request.getTopK()).isEqualTo(10);
        assertThat(request.getSimilarityThreshold()).isEqualTo(0.65);
        assertThat(request.hasFilterExpression()).isTrue();
        assertThat(request.getFilterExpression().toString()).contains(organizationId.toString());
        assertThat(results).containsExactly(new KnowledgeSearchService.KnowledgeSource(
                documentId.toString(), "leave-policy.pdf", 3, "Annual leave is 20 days."));
    }

    @Test
    void rejectsInvalidSearchBeforeCallingVectorStore() {
        KnowledgeSearchService service = new KnowledgeSearchService(vectorStore);

        assertThatThrownBy(() -> service.searchWithinOrganization(null, "question", 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.searchWithinOrganization(UUID.randomUUID(), " ", 5))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(vectorStore);
    }
}
