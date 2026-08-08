package io.github.jiangxianze.ragregressiongate;

public record RetrievedItem(String id, String documentId, double score) {
    public RetrievedItem {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("retrieved item id is required");
        }
        documentId = documentId == null || documentId.isBlank() ? id : documentId;
    }
}
