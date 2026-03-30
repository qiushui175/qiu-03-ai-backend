package com.qiushui.qiu03aiagentbackend.multiagent;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多Agent协作 - 协调者Agent拆解后的子任务结构
 */
@Data
@NoArgsConstructor
public class TaskDecomposition {
    /**
     * 目的地
     */
    private String destination;

    /**
     * 旅行天数
     */
    private int days;

    /**
     * 预算
     */
    private String budget;

    /**
     * 美食子任务
     */
    private String foodTask;

    /**
     * 交通子任务
     */
    private String transportTask;

    /**
     * 住宿子任务
     */
    private String hotelTask;
}