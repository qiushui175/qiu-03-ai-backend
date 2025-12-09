package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className MultiQueryExpander
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 15:26
 * @since 1.0
 */
@Component
public class MyMultiQueryExpander {

    @Resource
    private ChatClient.Builder chatClientBuilder;

    public List<Query> expandQuery(String query, int count) {
        MultiQueryExpander queryExpander = MultiQueryExpander.builder().chatClientBuilder(chatClientBuilder)
                .numberOfQueries(count).build();
        List<Query> queries = queryExpander.expand(new Query(query));
        return queries;
    }

}
