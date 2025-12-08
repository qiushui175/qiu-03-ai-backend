package com.qiushui.qiu03aiagentbackend.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppDocumentLoader
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/8 15:33
 * @since 1.0
 */

@Component
@Slf4j
public class GourmetAppDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    public GourmetAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    /**
     * 加载美食应用相关的文档
     * @return
     */
    public List<Document> loadDocuments() {
        log.info("Loading Gourmet App documents...");
        List<Document> allDocuments = new ArrayList<>();
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath*:document/*.md");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeBlockquote(false)
                        .withIncludeCodeBlock(false)
                        .withAdditionalMetadata("filename", filename)
                        .build();

                MarkdownDocumentReader documentReader = new MarkdownDocumentReader(resource, config);
                allDocuments.addAll(documentReader.get());
            }
        } catch (IOException e) {
            log.error("Error loading documents: ", e);
        }

        log.info("Loaded {} documents.", allDocuments.size());
        return allDocuments;
    }

}
