package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppVectorStoreConfig
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/8 16:05
 * @since 1.0
 */
@Configuration
public class GourmetAppVectorStoreConfig {

    @Resource
    private GourmetAppDocumentLoader gourmetAppDocumentLoader;

    /**
     * 美食应用向量存储
     * @param embeddingModel
     * @return
     */
    @Bean
    VectorStore gourmetAppVectorStore(EmbeddingModel embeddingModel){
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
        List<Document> documents = gourmetAppDocumentLoader.loadDocuments();
        simpleVectorStore.add(documents);
        return simpleVectorStore;
    }

}
