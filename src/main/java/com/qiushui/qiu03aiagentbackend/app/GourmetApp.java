package com.qiushui.qiu03aiagentbackend.app;

import com.qiushui.qiu03aiagentbackend.advisor.MyLoggerAdvisor;
import com.qiushui.qiu03aiagentbackend.rag.GourmetAppRagCustomAdvisorFactory;
import com.qiushui.qiu03aiagentbackend.rag.MyQueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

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
    private static final String SYSTEM_PROMPT = "你是一个美食专家，擅长推荐各种美食和餐厅、解答烹饪技巧、解答食材知识、介绍美食文化。无论用户提出什么样的美食相关问题，你都能提供专业的建议和推荐。";

    private static final Integer MAX_MEMORY_TURNS = 10;

    @Resource
    private MyQueryRewriter myQueryRewriter;

    @Resource
    @Lazy
    private VectorStore gourmetAppVectorStore;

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

    /**
     * 普通对话
     *
     * @param userInput
     * @param chatId
     * @return
     */
    public String doChat(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(userInput)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .call().chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        return response;
    }

    record recommendListReport(String name, List<String> menu) {

    }

    /**
     * 生成推荐清单的对话
     *
     * @param userInput
     * @param chatId
     * @return
     */
    public String doChatWithReport(String userInput, String chatId) {
        recommendListReport recommendListReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "请根据之前的对话内容，生成一个名称为{用户名}推荐清单，列出推荐的餐厅名称及其特色菜品。将推荐清单以结构化的方式返回，方便用户查看。")
                .user(userInput)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .call()
                .entity(recommendListReport.class);
        return recommendListReport.toString();
    }


    public String doChatWithRAG(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(userInput)
                // 记忆内容
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .advisors(new MyLoggerAdvisor())
                // RAG内容
                .advisors(new QuestionAnswerAdvisor(gourmetAppVectorStore))
                .call()
                .chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        log.info("RAG Response: {}", response);
        return response;
    }

    @Resource
    @Lazy
    private VectorStore pgVectorStore;

    public String doChatWithRAGUsePgStore(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(userInput)
                // 记忆内容
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .advisors(new MyLoggerAdvisor())
                // RAG内容
                .advisors(new QuestionAnswerAdvisor(pgVectorStore))
                .call()
                .chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        log.info("RAG Response: {}", response);
        return response;
    }

    public String doChatWithRAGUseRewriter(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(myQueryRewriter.doRewrite(userInput))
                // 记忆内容
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .advisors(new MyLoggerAdvisor())
                // RAG内容
                .advisors(new QuestionAnswerAdvisor(gourmetAppVectorStore))
                .call()
                .chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        log.info("RAG Response: {}", response);
        return response;
    }



    public String doChatWithRAGUseCustomAdvisor(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(myQueryRewriter.doRewrite(userInput))
                // 记忆内容
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .advisors(new MyLoggerAdvisor())
                // RAG内容,这里使用自定义的顾问检索
                .advisors(GourmetAppRagCustomAdvisorFactory.createAdvisor(gourmetAppVectorStore))
                .call()
                .chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        return response;
    }

    @Resource
    private ToolCallback[] allTools;

    public String doChatWithTools(String userInput, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(userInput)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, MAX_MEMORY_TURNS))
                .tools(allTools)
                .call().chatResponse();
        String response = chatResponse.getResult().getOutput().getText();
        return response;
    }
}
