package com.qiushui.qiu03aiagentbackend.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className TerminateTool
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2026/1/7 21:29
 * @since 1.0
 */
@Component
public class TerminateTool {
    @Tool(description = "Terminate the current agent's task. " +
            "When you hava finished all your work, use this tool to end the task.")
    public String terminate() {
        return "Task terminated.";
    }
}
