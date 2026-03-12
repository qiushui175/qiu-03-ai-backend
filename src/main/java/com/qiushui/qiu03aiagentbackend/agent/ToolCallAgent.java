package com.qiushui.qiu03aiagentbackend.agent;

import cn.hutool.Hutool;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.qiushui.qiu03aiagentbackend.pojo.ActRecord;
import com.qiushui.qiu03aiagentbackend.service.TraceCollector;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author qiu
 * @version 1.0
 * @className QiuManus
 * @packageName com.qiushui.qiu03aiagentbackend.agent
 * @Description
 * @date 2026/1/7 21:03
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {
    private final TraceCollector traceCollector;

    // 可使用的工具
    private final ToolCallback[] availableTools;

    private ChatResponse toolCallbackResponse;

    private final ToolCallingManager toolCallingManager;

    // 自主控制工具调用
    private final ChatOptions chatOptions;

    public ToolCallAgent(ToolCallback[] availableTools, TraceCollector traceCollector) {
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();
        this.chatOptions = DashScopeChatOptions.builder()
                .withProxyToolCalls(true)
                .build();
        this.traceCollector = traceCollector;
    }

    @Override
    public boolean think() {

        try {
            // 1 校验提示词并且拼接
            List<Message> messageHistory = getMessageHistory();
            if (StrUtil.isNotBlank(getNextStepPrompt())) {
                UserMessage userMessage = new UserMessage(getNextStepPrompt());
                messageHistory.add(userMessage);
            }

            Prompt prompt = new Prompt(messageHistory, this.chatOptions);
            ChatResponse chatResponse = getChatClient().prompt(prompt)
                    .system(getSystemPrompt())
                    .tools(availableTools)
                    .call()
                    .chatResponse();

            this.toolCallbackResponse = chatResponse;

            // 助手信息
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            String thought = assistantMessage.getText();
            log.info("工具调用助手信息: {}", assistantMessage.getText());
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            log.info("工具调用列表: {}", toolCalls);
            String collect = toolCalls.stream().map(toolCall -> String.format("工具名称: %s, 参数: %s", toolCall.name(), toolCall.arguments()))
                    .collect(Collectors.joining("\n"));
            log.info("工具调用详情: \n{}", collect);



            if (toolCalls != null && !toolCalls.isEmpty()) {
                // 假设一个 step 只调用一个工具（或合并多个）
                // 你可以按需拆分为多个 step
                AssistantMessage.ToolCall firstTool = toolCalls.get(0);
                ActRecord.ReasoningStep step = new ActRecord.ReasoningStep(
                        java.util.UUID.randomUUID().toString(),
                        messageHistory.size(), // 你需要维护 step 序号，见下文
                        thought,
                        firstTool.name(),
                        JSONUtil.toBean(firstTool.arguments(), Map.class), // 解析 JSON 字符串为 Map
                        null, // observation 稍后在 act() 中填充
                        java.time.Instant.now()
                );
                traceCollector.addStep(step);
            }

            // 如果不需要调用工具，则返回false
            if (toolCalls == null || toolCalls.isEmpty()) {
                messageHistory.add(assistantMessage);
                return false;
            }
            return true;

//            List<Message> currentHistory = getMessageHistory();
//            // 构造临时请求列表，不污染历史
//            List<Message> requestMessages = new ArrayList<>(currentHistory);
//            if (StrUtil.isNotBlank(getNextStepPrompt())) {
//                requestMessages.add(new UserMessage(getNextStepPrompt()));
//            }
//
//            ChatResponse chatResponse = getChatClient().prompt(new Prompt(requestMessages, this.chatOptions))
//                    .system(getSystemPrompt())
//                    .tools(availableTools)
//                    .call()
//                    .chatResponse();
//
//            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
//            this.toolCallbackResponse = chatResponse;
//
//            // 将 AI 的回复加入正式历史，保持上下文连贯
//            currentHistory.add(assistantMessage);
//
//            if (assistantMessage.hasToolCalls()) {
//                return true; // 有工具调用，继续 act
//            } else {
//                return false; // 无工具调用，任务结束
//            }
        } catch (Exception e) {
            log.error("处理消息时发生错误: {}", e.getMessage(), e);
            getMessageHistory().add(new AssistantMessage("处理消息时发生错误: " + e.getMessage()));
            return false;
        }
    }

    @Override
    public String act() {

        if (!toolCallbackResponse.hasToolCalls()) {
            return "No tool calls to act upon.";
        }

        Prompt prompt = new Prompt(getMessageHistory(), this.chatOptions);

        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallbackResponse);
        setMessageHistory(toolExecutionResult.conversationHistory());

        ToolResponseMessage message = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());

        boolean b = message.getResponses().stream().anyMatch(resp -> resp.name().equals("terminate"));
        if (b) {
            this.setState(AgentState.FINISHED);
        }
        String inf = message.getResponses().stream()
                .map(resp -> String.format("工具名称: %s, 输出: %s", resp.name(), resp.responseData()))
                .collect(Collectors.joining("\n"));
        log.info("工具执行结果: \n{}", inf);
        return inf;
    }
}
