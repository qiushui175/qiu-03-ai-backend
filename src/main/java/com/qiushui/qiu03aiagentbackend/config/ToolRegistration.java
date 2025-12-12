package com.qiushui.qiu03aiagentbackend.config;

import com.qiushui.qiu03aiagentbackend.tools.*;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author qiu
 * @version 1.0
 * @className ToolRegistration
 * @packageName com.qiushui.qiu03aiagentbackend.config
 * @Description
 * @date 2025/12/12 18:59
 * @since 1.0
 */
@Configuration
public class ToolRegistration {

    @Bean
    public ToolCallback[] allTools() {
        return ToolCallbacks.from(
                new DownloadFileTool(),
                new FileOperationTool(),
                new SearchTool(),
                new WebScrapingTool()
                // 命令行工具，如果需要启用，请取消注释
//                new WinTerminalTool()
        );
    }

}
