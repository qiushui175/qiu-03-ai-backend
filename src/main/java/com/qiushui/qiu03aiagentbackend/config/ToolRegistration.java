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

//    @Bean
//    public ToolCallback[] allTools() {
//        return ToolCallbacks.from(
//                new DownloadFileTool(),
//                new FileOperationTool(),
//                new SearchTool(),
//                new WebScrapingTool(),
//                new PdfGeneratorTool()
//                // 命令行工具，如果需要启用，请取消注释
////                new WinTerminalTool()
//        );
//    }

    // 从spring中获取所有的ToolCallback的实现类
    @Bean
    public ToolCallback[] allTools(DownloadFileTool downloadFileTool,
                                   FileOperationTool fileOperationTool,
                                   SearchTool searchTool,
                                   WebScrapingTool webScrapingTool,
                                   PdfGeneratorTool pdfGeneratorTool,
                                   TerminateTool terminateTool
    ) {
        return ToolCallbacks.from(
                downloadFileTool,
                fileOperationTool,
                searchTool,
                webScrapingTool,
                pdfGeneratorTool,
                terminateTool
        );

    }

}
