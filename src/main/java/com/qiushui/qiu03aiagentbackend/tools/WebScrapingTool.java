package com.qiushui.qiu03aiagentbackend.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className WebScrapingTool
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2025/12/12 18:13
 * @since 1.0
 */
@Component
public class WebScrapingTool {

    @Tool(description = "scrape content from a web page")
    public String scrapeWebPage(@ToolParam(description = "the URL of the web page to scrape") String url) {
        // 实现网页内容抓取的逻辑
        try {
            Document document = Jsoup.connect(url).get();
            return document.html();
        } catch (Exception e) {
            return "Error scraping web page: " + e.getMessage();
        }
    }

}
