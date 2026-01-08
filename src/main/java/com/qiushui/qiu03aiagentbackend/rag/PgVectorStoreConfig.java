package com.qiushui.qiu03aiagentbackend.rag;

import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import jakarta.annotation.Resource;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * @author qiu
 * @version 1.0
 * @className PgVectorStoreConfig
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 13:53
 * @since 1.0
 */
//@Configuration
public class PgVectorStoreConfig {

    @Resource
    public GourmetAppDocumentLoader gourmetAppDocumentLoader;

    @Bean
    public VectorStore pgVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel dashScopeEmbeddingModel) {
        PgVectorStore pgVectorStore = PgVectorStore.builder(jdbcTemplate, dashScopeEmbeddingModel)
                .dimensions(1536)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .schemaName("public")
                .vectorTableName("gourmet_app_vectors")
                .maxDocumentBatchSize(10000)
                .build();
        // 这里的插入操作只需执行一次，注释掉以防重复插入，只需要在项目最开始的时候执行一次即可
//        pgVectorStore.add(gourmetAppDocumentLoader.loadDocuments());
        return pgVectorStore;
    }

}
