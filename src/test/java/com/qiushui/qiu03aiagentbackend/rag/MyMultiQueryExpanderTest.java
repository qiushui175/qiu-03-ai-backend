package com.qiushui.qiu03aiagentbackend.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.rag.Query;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className MyMultiQueryExpanderTest
 * @packageName com.qiushui.qiu03aiagentbackend.rag
 * @Description
 * @date 2025/12/9 15:29
 * @since 1.0
 */
@SpringBootTest
class MyMultiQueryExpanderTest {

    @Resource
    MyMultiQueryExpander myMultiQueryExpander;

    @Test
    void expandQuery() {
        List<Query> queries = myMultiQueryExpander.expandQuery("我想吃辣的，有什么推荐吗？啊啊啊啊啊辣辣", 3);
        System.out.println(queries);
    }
}