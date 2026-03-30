package com.qiushui.qiu03aiagentbackend.multiagent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;

/**
 * 多Agent协作 - 单个Agent的封装
 * 每个Agent有自己的角色、系统提示词和ChatClient
 */
@Slf4j
public class BaseAgent {

    private final AgentRole role;
    private final ChatClient chatClient;

    public BaseAgent(AgentRole role, ChatModel chatModel) {
        this.role = role;
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(role.getSystemPrompt())
                .build();
    }

    /**
     * Agent执行任务
     *
     * @param userMessage 用户消息/任务描述
     * @return Agent的回复
     */
    public String execute(String userMessage) {
        log.info(">>> [{}] 开始执行任务，输入: {}", role.getRoleName(), userMessage);

        ChatResponse chatResponse = chatClient
                .prompt()
                .user(userMessage)
                .call()
                .chatResponse();

        String result = chatResponse.getResult().getOutput().getText();
        log.info("<<< [{}] 任务完成，输出: {}", role.getRoleName(), result);
        return result;
    }

    public AgentRole getRole() {
        return role;
    }
}