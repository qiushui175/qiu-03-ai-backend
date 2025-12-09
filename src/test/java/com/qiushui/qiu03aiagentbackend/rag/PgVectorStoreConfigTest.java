package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Lazy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className PgVectorStoreConfigTest
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 14:01
 * @since 1.0
 */
@SpringBootTest
class PgVectorStoreConfigTest {

    @Resource
    @Lazy
    VectorStore pgVectorStore;

    @Test
    void pgVectorStore() {

        List<Document> documentList = List.of(
                new Document("今天天气真好"),
                new Document("我喜欢吃苹果"),
                new Document("鸡蛋是营养丰富的食物")
        );

        pgVectorStore.add(documentList);

        List<Document> results = pgVectorStore.similaritySearch(SearchRequest.builder().query("我想吃东西").topK(3).build());
        assertNotNull(results);
    }
}