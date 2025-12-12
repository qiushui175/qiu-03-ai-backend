package com.qiushui.qiu03aiagentbackend.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppContextAugmenterFactory
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 16:59
 * @since 1.0
 */
public class GourmetAppContextAugmenterFactory {

    private static PromptTemplate emptyContextPromptTemplate = new PromptTemplate(
            "你应该输出以下内容：" +
                    "抱歉，我无法回答您的问题，我只能回答我知道的美食相关的内容。"
    );
    public static ContextualQueryAugmenter createInstance(){
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();
    }

}
