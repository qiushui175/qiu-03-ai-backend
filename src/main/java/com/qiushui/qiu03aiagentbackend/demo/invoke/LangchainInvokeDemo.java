package com.qiushui.qiu03aiagentbackend.demo.invoke;

import com.qiushui.qiu03aiagentbackend.config.AliyunConfig;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className LangchainInvokeDemo
 * @packageName com.qiushui.qiu03aiagentbackend.demo.invoke
 * @Description
 * @date 2025/11/13 17:21
 * @since 1.0
 */
//@Component
public class LangchainInvokeDemo implements CommandLineRunner {

    @Resource
    private AliyunConfig aliyunConfig;


    @Override
    public void run(String... args) throws Exception {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
                .apiKey(aliyunConfig.getAccessKeySecret())
                .modelName("qwen-plus")
                .build();

        String response = qwenChatModel.chat("请用中文介绍一下Langchain4j。");
        System.out.println("respone:" + response);
    }
}
