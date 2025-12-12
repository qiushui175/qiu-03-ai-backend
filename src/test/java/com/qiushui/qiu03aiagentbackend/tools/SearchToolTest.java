package com.qiushui.qiu03aiagentbackend.tools;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className SearchToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2025/12/12 18:01
 * @since 1.0
 */
@SpringBootTest
class SearchToolTest {

    @Resource
    private SearchTool searchTool;

    @Test
    void search() {
        String search = searchTool.search("明天杭州的天气");
        System.out.println(search);
    }
}