package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppDocumentLoaderTest
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/8 15:49
 * @since 1.0
 */
@SpringBootTest
class GourmetAppDocumentLoaderTest {

    @Resource
    GourmetAppDocumentLoader gourmetAppDocumentLoader;

    @Test
    void loadDocuments() {
        gourmetAppDocumentLoader.loadDocuments();
    }
}