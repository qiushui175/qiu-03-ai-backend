package com.qiushui.qiu03aiagentbackend.tools;

import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className WebScrapingToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2025/12/12 18:15
 * @since 1.0
 */
class WebScrapingToolTest {

    @Test
    void scrapeWebPage() {

        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String content = webScrapingTool.scrapeWebPage("https://www.baidu.com");
        System.out.println(content);

    }
}