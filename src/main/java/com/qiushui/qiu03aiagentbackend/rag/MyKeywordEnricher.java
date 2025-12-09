package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className MyLeywordEnricher
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description 为文档补充元信息
 * @date 2025/12/9 15:00
 * @since 1.0
 */
@Component
public class MyKeywordEnricher {

    @Resource
    private ChatModel dashScopeChatModel;

    public List<Document> enrichDocuments(List<Document> documentList, int count){
        // 自动补充元信息
        KeywordMetadataEnricher keywordMetadataEnricher = new KeywordMetadataEnricher(dashScopeChatModel, count);
        return keywordMetadataEnricher.apply(documentList);
    }

}
