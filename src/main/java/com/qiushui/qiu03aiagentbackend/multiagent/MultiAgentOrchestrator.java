package com.qiushui.qiu03aiagentbackend.multiagent;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 多Agent协作 - 编排器（核心）
 *
 * 协作流程：
 * 1. 协调者Agent 分析用户需求，拆解为子任务
 * 2. 美食Agent、交通Agent、住宿Agent 并行执行各自的子任务
 * 3. 汇总Agent 将所有结果整合为最终旅行方案
 */
@Component
@Slf4j
public class MultiAgentOrchestrator {

    private final BaseAgent coordinatorAgent;
    private final BaseAgent foodAgent;
    private final BaseAgent transportAgent;
    private final BaseAgent hotelAgent;
    private final BaseAgent summaryAgent;

    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    public MultiAgentOrchestrator(ChatModel dashScopeChatModel) {
        this.coordinatorAgent = new BaseAgent(AgentRole.COORDINATOR, dashScopeChatModel);
        this.foodAgent = new BaseAgent(AgentRole.FOOD_EXPERT, dashScopeChatModel);
        this.transportAgent = new BaseAgent(AgentRole.TRANSPORT_EXPERT, dashScopeChatModel);
        this.hotelAgent = new BaseAgent(AgentRole.HOTEL_EXPERT, dashScopeChatModel);
        this.summaryAgent = new BaseAgent(AgentRole.SUMMARY_EXPERT, dashScopeChatModel);
    }

    /**
     * 执行多Agent协作的旅行规划
     *
     * @param userInput 用户原始输入，例如 "我想去成都玩3天，预算5000元"
     * @return 多Agent协作的完整结果
     */
    public MultiAgentResult plan(String userInput) {
        log.info("========== 多Agent协作开始 ==========");
        log.info("用户输入: {}", userInput);

        // ========== 第一阶段：协调者拆解任务 ==========
        log.info("---------- 第一阶段：任务拆解 ----------");
        String coordinatorResponse = coordinatorAgent.execute(userInput);
        TaskDecomposition task = parseTaskDecomposition(coordinatorResponse);
        log.info("任务拆解结果: {}", JSONUtil.toJsonStr(task));

        // ========== 第二阶段：多Agent并行执行 ==========
        log.info("---------- 第二阶段：并行执行子任务 ----------");

        // 使用 CompletableFuture 并行执行三个Agent的任务
        CompletableFuture<String> foodFuture = CompletableFuture.supplyAsync(
                () -> foodAgent.execute(
                        String.format("目的地：%s，旅行天数：%d天，预算：%s。具体需求：%s",
                                task.getDestination(), task.getDays(), task.getBudget(), task.getFoodTask())),
                executor
        );

        CompletableFuture<String> transportFuture = CompletableFuture.supplyAsync(
                () -> transportAgent.execute(
                        String.format("目的地：%s，旅行天数：%d天，预算：%s。具体需求：%s",
                                task.getDestination(), task.getDays(), task.getBudget(), task.getTransportTask())),
                executor
        );

        CompletableFuture<String> hotelFuture = CompletableFuture.supplyAsync(
                () -> hotelAgent.execute(
                        String.format("目的地：%s，旅行天数：%d天，预算：%s。具体需求：%s",
                                task.getDestination(), task.getDays(), task.getBudget(), task.getHotelTask())),
                executor
        );

        // 等待所有Agent完成
        CompletableFuture.allOf(foodFuture, transportFuture, hotelFuture).join();

        String foodResult = foodFuture.join();
        String transportResult = transportFuture.join();
        String hotelResult = hotelFuture.join();

        // ========== 第三阶段：汇总Agent整合结果 ==========
        log.info("---------- 第三阶段：汇总整合 ----------");

        String summaryInput = String.format(
                "用户需求：%s\n\n" +
                        "目的地：%s，旅行天数：%d天，预算：%s\n\n" +
                        "=== 美食专家的建议 ===\n%s\n\n" +
                        "=== 交通专家的建议 ===\n%s\n\n" +
                        "=== 住宿专家的建议 ===\n%s\n\n" +
                        "请将以上所有信息整合成一份完整的旅行攻略。",
                userInput, task.getDestination(), task.getDays(), task.getBudget(),
                foodResult, transportResult, hotelResult
        );

        String finalPlan = summaryAgent.execute(summaryInput);

        log.info("========== 多Agent协作完成 ==========");

        return MultiAgentResult.builder()
                .userInput(userInput)
                .taskDecomposition(task)
                .foodResult(foodResult)
                .transportResult(transportResult)
                .hotelResult(hotelResult)
                .finalPlan(finalPlan)
                .build();
    }

    /**
     * 解析协调者返回的JSON为TaskDecomposition对象
     * 做了容错处理，如果解析失败则使用默认值
     */
    private TaskDecomposition parseTaskDecomposition(String response) {
        try {
            // 尝试从响应中提取JSON部分
            String json = response.trim();
            // 如果响应中包含```json代码块，提取其中的内容
            if (json.contains("```json")) {
                json = json.substring(json.indexOf("```json") + 7);
                json = json.substring(0, json.indexOf("```"));
            } else if (json.contains("```")) {
                json = json.substring(json.indexOf("```") + 3);
                json = json.substring(0, json.indexOf("```"));
            }
            // 如果响应中包含{...}，提取JSON对象
            if (json.contains("{")) {
                json = json.substring(json.indexOf("{"), json.lastIndexOf("}") + 1);
            }
            return JSONUtil.toBean(json.trim(), TaskDecomposition.class);
        } catch (Exception e) {
            log.warn("解析协调者响应失败，使用默认任务拆解。原始响应: {}", response, e);
            // 容错：返回默认的任务拆解
            TaskDecomposition fallback = new TaskDecomposition();
            fallback.setDestination("未知目的地");
            fallback.setDays(3);
            fallback.setBudget("不限");
            fallback.setFoodTask("推荐当地特色美食");
            fallback.setTransportTask("推荐最佳交通方案");
            fallback.setHotelTask("推荐合适的住宿");
            return fallback;
        }
    }
}