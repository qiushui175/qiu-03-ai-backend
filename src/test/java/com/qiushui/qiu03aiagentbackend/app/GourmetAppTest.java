package com.qiushui.qiu03aiagentbackend.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppTest
 * @packageName com.qiushui.qiu03aiagentbackend.app
 * @Description
 * @date 2025/11/13 19:13
 * @since 1.0
 */
@SpringBootTest
class GourmetAppTest {

    @Resource
    private GourmetApp gourmetApp;

    @Test
    void doChat() {

        String chatId = "test-chat-001";

        String message = "我想吃点辣的，有什么推荐吗？";
        String response1 = gourmetApp.doChat(message, chatId);

//        System.out.println("User: " + message);
//        System.out.println("GourmetApp: " + response1);

        message = "那你能推荐一家附近的北京菜吗？";
        String response2 = gourmetApp.doChat(message, chatId);
//        System.out.println("User: " + message);
//        System.out.println("GourmetApp: " + response2);

        message = "你还记得我想吃什么口味的吗，你还记得我想吃什么菜吗？";
        String response3 = gourmetApp.doChat(message, chatId);
//        System.out.println("User: " + message);
//        System.out.println("GourmetApp: " + response3);
    }

    @Test
    void doChatWithReport() {
        String s = gourmetApp.doChatWithReport("我叫秋水，帮我推荐一些川菜", "test-chat-002");
        System.out.println(s);
    }

    @Test
    void doChatWithRAG(){
        gourmetApp.doChatWithRAG("鸡蛋的新鲜程度会影响菜肴的口感吗？", "test-chat-003");
    }

    @Test
    void doChatWithPGStore(){
        gourmetApp.doChatWithRAGUsePgStore("请问失恋了怎么办", "test-chat-004");
    }

    @Test
    void doChatWithRAGUseRewriter(){
        gourmetApp.doChatWithRAGUseRewriter("我是一个喜欢吃辣的人，请你推荐一些可以在北京这边找到的有特色的", "test-chat-005");
    }


    @Test
    void doChatWithRAGUseCustomAdvisor(){
        gourmetApp.doChatWithRAGUseCustomAdvisor("我失恋了怎么办", "test-chat-006");
        gourmetApp.doChatWithRAGUseCustomAdvisor("推荐吃的", "test-chat-007");
    }
}