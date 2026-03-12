// 文件路径: src/main/java/com/qiushui/qiu03aiagentbackend/pojo/ActRecord.java

package com.qiushui.qiu03aiagentbackend.pojo;

import lombok.Builder;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 可解释推理链路的数据模型
 */
public class ActRecord {

    public record ReasoningStep(
            String stepId,
            int order,
            String thought,
            String actionName,
            Map<String, Object> actionInput,
            Object observation,
            Instant timestamp
    ) {}

    // 注意：record 上只能用 @Builder，不能用 @Data
    @Builder
    public record ReasoningTrace(
            String traceId,
            String userId,
            String userQuery,
            List<ReasoningStep> steps,
            String finalAnswer,
            Instant startTime,
            Instant endTime
    ) {}
}