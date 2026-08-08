package io.github.jiangxianze.ragregressiongate;

import java.util.List;
import java.util.Map;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

public final class SpringAiVectorStoreAdapter implements RetrievalAdapter {
    private final VectorStore vectorStore;

    public SpringAiVectorStoreAdapter(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public QueryResult retrieve(GoldenQuery query) {
        long started = System.nanoTime();
        List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder()
                .query(query.text())
                .topK(query.topK())
                .similarityThresholdAll()
                .build());
        long latencyMs = (System.nanoTime() - started) / 1_000_000;
        List<RetrievedItem> items = documents.stream().map(SpringAiVectorStoreAdapter::toItem).toList();
        return new QueryResult(query.id(), latencyMs, items);
    }

    private static RetrievedItem toItem(Document document) {
        Map<String, Object> metadata = document.getMetadata();
        String chunkId = stringValue(metadata.get("chunkId"), document.getId());
        String documentId = stringValue(metadata.get("documentId"), document.getId());
        return new RetrievedItem(chunkId, documentId, document.getScore() == null ? 0 : document.getScore());
    }

    private static String stringValue(Object value, String fallback) {
        return value == null || value.toString().isBlank() ? fallback : value.toString();
    }
}
