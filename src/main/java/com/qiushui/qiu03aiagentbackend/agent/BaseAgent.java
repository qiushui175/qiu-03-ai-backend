package com.qiushui.qiu03aiagentbackend.agent;

import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className BaseAgent
 * @packageName com.qiushui.qiu03aiagentbackend.agent
 * @Description
 * @date 2026/1/7 20:44
 * @since 1.0
 */
@Data
@Slf4j
public abstract class BaseAgent {

    private String name;

    private String systemPrompt;
    private String nextStepPrompt;

    private AgentState state = AgentState.IDLE;

    private int currentStep = 0;
    private int maxSteps = 10;

    // Chat client
    private ChatClient chatClient;

    // Message history
    private List<Message> messageHistory = new ArrayList<>();

    public String run(String userInput) {
        if (this.state != AgentState.IDLE) {
            log.warn("Agent {} is not in IDLE state. Current state: {}", name, state);
            throw new RuntimeException("Agent is not in IDLE state");
        }
        if (StrUtil.isBlank(userInput)) {
            log.warn("User input is blank");
            throw new RuntimeException("User input is blank");
        }

        this.state = AgentState.RUNNING;
        messageHistory.add(new UserMessage(userInput));

        List<String> stepOutputs = new ArrayList<>();
        while (currentStep < maxSteps) {
            String stepOutput;
            try {
                stepOutput = step();
            } catch (Exception e) {
                log.error("Error during agent {} step {}: {}", name, currentStep, e.getMessage());
                this.state = AgentState.ERROR;
                throw new RuntimeException("Error during agent step: " + e.getMessage());
            }
            stepOutputs.add(stepOutput);
            currentStep++;
            if (this.state == AgentState.FINISHED) {
                break;
            }
        }

        if (this.state != AgentState.FINISHED) {
            log.warn("Agent {} reached max steps {} without finishing", name, maxSteps);
            this.state = AgentState.ERROR;
            throw new RuntimeException("Agent reached max steps without finishing");
        }
        log.info("Agent {} finished successfully in {} steps", name, currentStep);
        return String.join("\n", stepOutputs);
    }

    public abstract String step();

    public void cleanup() {
        log.info("Cleaning up agent: {}", name);
        messageHistory.clear();
        currentStep = 0;
        state = AgentState.IDLE;
    }
}
