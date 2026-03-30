package com.qiushui.qiu03aiagentbackend.multiagent;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 多Agent协作测试
 */
@SpringBootTest
class MultiAgentOrchestratorTest {

    @Resource
    private MultiAgentOrchestrator multiAgentOrchestrator;

    @Test
    void testPlan() {
        // 测试1：基本的旅行规划
        String userInput = "我想去成都玩3天，预算5000元，喜欢吃辣，从北京出发";
        MultiAgentResult result = multiAgentOrchestrator.plan(userInput);

        System.out.println("============ 最终旅行方案 ============");
        System.out.println(result.getFinalPlan());
        System.out.println("=====================================");
    }

    @Test
    void testPlanWithMinimalInput() {
        // 测试2：简单输入
        String userInput = "帮我规划一个去杭州的周末旅行";
        MultiAgentResult result = multiAgentOrchestrator.plan(userInput);

        System.out.println("============ 最终旅行方案 ============");
        System.out.println(result.getFinalPlan());
        System.out.println("=====================================");
    }

    @Test
    void testPlanLuxury() {
        // 测试3：高预算旅行
        String userInput = "我和女朋友想去三亚度假5天，预算2万，想住海景房，体验一下当地海鲜";
        MultiAgentResult result = multiAgentOrchestrator.plan(userInput);

        System.out.println("============ 各Agent结果 ============");
        System.out.println("--- 美食 ---");
        System.out.println(result.getFoodResult());
        System.out.println("--- 交通 ---");
        System.out.println(result.getTransportResult());
        System.out.println("--- 住宿 ---");
        System.out.println(result.getHotelResult());
        System.out.println("============ 最终旅行方案 ============");
        System.out.println(result.getFinalPlan());
        System.out.println("=====================================");
    }
}