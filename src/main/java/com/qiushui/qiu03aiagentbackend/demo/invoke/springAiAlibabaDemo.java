package com.qiushui.qiu03aiagentbackend.demo.invoke;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className springAiAlibabaDemo
 * @packageName com.qiushui.qiu03aiagentbackend.demo.invoke
 * @Description
 * @date 2025/11/13 17:09
 * @since 1.0
 */
//@Component
public class springAiAlibabaDemo implements CommandLineRunner {

    @Resource
    private final ChatModel dashScopeChatModel;

    public springAiAlibabaDemo(ChatModel dashScopeChatModel) {
        this.dashScopeChatModel = dashScopeChatModel;
    }


    @Override
    public void run(String... args) throws Exception {
        System.out.println(dashScopeChatModel.call(new Prompt("你好，请问你是谁")).getResult().getOutput().getContent());
    }
}
