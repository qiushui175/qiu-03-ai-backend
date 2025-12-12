package com.qiushui.qiu03aiagentbackend.rag;

import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppRagCustomAdvisorFactory
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 16:54
 * @since 1.0
 */
public class GourmetAppRagCustomAdvisorFactory {

    public static Advisor createAdvisor(VectorStore vectorStore, String queryKey, String queryValue) {
        VectorStoreDocumentRetriever.Builder documentRetrieverBuilder = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(5);
        if (queryValue != null && queryKey != null) {
            Filter.Expression expression = new FilterExpressionBuilder().eq(queryKey, queryValue).build();

            documentRetrieverBuilder.filterExpression(expression);
        }
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetrieverBuilder.build())
                .queryAugmenter(GourmetAppContextAugmenterFactory.createInstance())
                .build();
    }


    public static Advisor createAdvisor(VectorStore vectorStore) {
        return createAdvisor(vectorStore, null, null);
    }
}
