package com.qiushui.qiu03aiagentbackend.controller;

import com.qiushui.qiu03aiagentbackend.multiagent.MultiAgentOrchestrator;
import com.qiushui.qiu03aiagentbackend.multiagent.MultiAgentResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 多Agent协作 - ��行规划接口
 */
@RestController
@RequestMapping("/multi-agent")
@Tag(name = "多Agent协作", description = "多Agent协作旅行规划接口")
@Slf4j
public class MultiAgentController {

    @Resource
    private MultiAgentOrchestrator multiAgentOrchestrator;

    /**
     * 多Agent协作 - 完整旅行规划
     * 返回各Agent的结果和最终汇总方案
     *
     * @param userInput 用户输入，例如 "我想去成都玩3天，预算5000元"
     * @return 完整的多Agent协作结果
     */
    @PostMapping("/plan")
    @Operation(summary = "多Agent协作旅行规划（完整结果）")
    public MultiAgentResult plan(@RequestParam String userInput) {
        return multiAgentOrchestrator.plan(userInput);
    }

    /**
     * 多Agent协作 - 仅返回最终旅行方案
     *
     * @param userInput 用户输入
     * @return 最终旅行方案文本
     */
    @PostMapping("/plan/simple")
    @Operation(summary = "多Agent协作旅行规划（仅返回最终方案）")
    public Map<String, String> planSimple(@RequestParam String userInput) {
        MultiAgentResult result = multiAgentOrchestrator.plan(userInput);
        Map<String, String> response = new HashMap<>();
        response.put("plan", result.getFinalPlan());
        return response;
    }

    /**
     * 多Agent协作 - 返回各阶段详细结果
     *
     * @param userInput 用户输入
     * @return 各Agent分步结果
     */
    @PostMapping("/plan/detail")
    @Operation(summary = "多Agent协作旅行规划（分步详细结果）")
    public Map<String, Object> planDetail(@RequestParam String userInput) {
        MultiAgentResult result = multiAgentOrchestrator.plan(userInput);
        Map<String, Object> response = new HashMap<>();
        response.put("userInput", result.getUserInput());
        response.put("taskDecomposition", result.getTaskDecomposition());

        Map<String, String> agentResults = new HashMap<>();
        agentResults.put("foodExpert", result.getFoodResult());
        agentResults.put("transportExpert", result.getTransportResult());
        agentResults.put("hotelExpert", result.getHotelResult());
        response.put("agentResults", agentResults);

        response.put("finalPlan", result.getFinalPlan());
        return response;
    }
}