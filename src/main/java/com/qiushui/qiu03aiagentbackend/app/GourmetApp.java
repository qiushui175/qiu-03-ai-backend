package com.qiushui.qiu03aiagentbackend.app;

import com.qiushui.qiu03aiagentbackend.advisor.MyLoggerAdvisor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetApp
 * @packageName com.qiushui.qiu03aiagentbackend.app
 * @Description
 * @date 2025/11/13 18:55
 * @since 1.0
 */
@Component
@Slf4j
public class GourmetApp {
    private final ChatClient chatClient;
    private static final String SYSTEM_PROMPT = "你是一个美食专家，擅长推荐各种美食和餐厅。无论用户提出什么样的美食相关问题，你都能提供专业的建议和推荐。";

    private static final Integer MAX_MEMORY_TURNS = 10;

    public GourmetApp(ChatModel dashScopeChatModel) {
        // 设置初始化记忆
        // 基于内存的记忆存储
        InMemoryChatMemory inMemoryChatMemory = new InMemoryChatMemory();
        ChatClient client = ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(new MessageChatMemoryAdvisor(inMemoryChatMemory), new MyLoggerAdvisor())
                .build();
        this.chatClient = client;
    }

    public String doChat(String userInput, String chatId) {
        ChatClient.CallResponseSpec callResponseSpec = chatClient
                .prompt()
                .user(userInput)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .call();
        String response = callResponseSpec.content();
        return response;
    }
}
