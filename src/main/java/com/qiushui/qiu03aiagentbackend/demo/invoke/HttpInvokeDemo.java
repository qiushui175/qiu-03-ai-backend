package com.qiushui.qiu03aiagentbackend.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.qiushui.qiu03aiagentbackend.config.AliyunConfig;
import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className HttpInvokeDemo
 * @packageName com.qiushui.qiu03aiagentbackend.demo.invoke
 * @Description
 * @date 2025/11/13 16:56
 * @since 1.0
 */

// 激活模块
//@Component
public class HttpInvokeDemo implements CommandLineRunner {

    @Resource
    private AliyunConfig aliyunConfig;

    @Override
    public void run(String... args) throws Exception {
        // DashScope API URL
        String url = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

        // API Key (replace with your actual API key)
        String apiKey = aliyunConfig.getAccessKeySecret();

        // Request body
        JSONObject requestBody = JSONUtil.createObj()
                .set("model", "qwen-plus")
                .set("messages", JSONUtil.createArray()
                        .set(JSONUtil.createObj()
                                .set("role", "system")
                                .set("content", "You are a helpful assistant."))
                        .set(JSONUtil.createObj()
                                .set("role", "user")
                                .set("content", "你是谁？"))
                );

        // Sending HTTP POST request
        HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .execute();

        // Printing the response
        System.out.println("Response Status: " + response.getStatus());
        System.out.println("Response Body: " + response.body());
    }
}