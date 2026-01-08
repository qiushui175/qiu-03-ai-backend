package com.qiushui.qiu03aiagentbackend.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className QiuManusTest
 * @packageName com.qiushui.qiu03aiagentbackend.agent
 * @Description
 * @date 2026/1/8 15:26
 * @since 1.0
 */
@SpringBootTest
class QiuManusTest {

    @Resource
    private QiuManus qiuManus;

    @Test
    public void testExample() {
        // 构建一个较为复杂的任务提供给QiuManus,和美食相关的，需要调用工具
        String userPrompt = "请帮我制定一个为期三天的美食旅游计划，每天包括早餐、午餐和晚餐的推荐菜品和餐厅，并且要提供给我一些相关图片，并且制作pdf文档。";
        String run = qiuManus.run(userPrompt);
        System.out.println(run);
    }

}