package com.qiushui.qiu03aiagentbackend.multiagent;

import lombok.Builder;
import lombok.Data;

/**
 * 多Agent协作 - 最终协作结果
 */
@Data
@Builder
public class MultiAgentResult {

    /**
     * 原始用户输入
     */
    private String userInput;

    /**
     * 协调者拆解的任务
     */
    private TaskDecomposition taskDecomposition;

    /**
     * 美食Agent的结果
     */
    private String foodResult;

    /**
     * 交通Agent的结果
     */
    private String transportResult;

    /**
     * 住宿Agent的结果
     */
    private String hotelResult;

    /**
     * 最终汇总的旅行方案
     */
    private String finalPlan;
}