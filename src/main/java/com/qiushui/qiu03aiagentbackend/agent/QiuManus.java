package com.qiushui.qiu03aiagentbackend.agent;

import com.qiushui.qiu03aiagentbackend.advisor.MyLoggerAdvisor;
import com.qiushui.qiu03aiagentbackend.service.TraceCollector;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className QiuManus
 * @packageName com.qiushui.qiu03aiagentbackend.agent
 * @Description
 * @date 2026/1/8 15:21
 * @since 1.0
 */
@Component
public class QiuManus extends ToolCallAgent{

    public QiuManus(ToolCallback[] availableTools, ChatModel dashscopeChatModel, TraceCollector traceCollector) {
        super(availableTools, traceCollector);

        this.setName("QiuManus");
        this.setSystemPrompt("You are QiuManus... " +
                "If you have gathered enough information to answer the user's request, " +
                "provide a final comprehensive response instead of calling more tools. " +
                "Do not repeat the same tool call with the same parameters.");
        this.setNextStepPrompt("Based on the user's request and the tools at your disposal, determine the best course of action to assist the user. " +
                "Decide whether to use a tool or provide a direct response. " +
                "If you choose to use a tool, specify which one and provide the necessary input. " +
                "If you can answer directly, do so concisely and clearly.");
        this.setMaxSteps(20);

        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }
}
