package io.github.jiangxianze.ragregressiongate;

@FunctionalInterface
public interface RetrievalAdapter {
    QueryResult retrieve(GoldenQuery query);
}
