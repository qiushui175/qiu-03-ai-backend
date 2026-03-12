// TraceCollector.java
package com.qiushui.qiu03aiagentbackend.service;

import com.qiushui.qiu03aiagentbackend.pojo.ActRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TraceCollector {
    private static class TraceContext {
        String traceId;
        String userId;
        String userQuery;
        Instant startTime;
        List<ActRecord.ReasoningStep> steps = new ArrayList<>();
    }

    private final ThreadLocal<TraceContext> contextHolder = new ThreadLocal<>();

    public void startTrace(String userId, String query) {
        TraceContext ctx = new TraceContext();
        ctx.traceId = UUID.randomUUID().toString();
        ctx.userId = userId;
        ctx.userQuery = query;
        ctx.startTime = Instant.now();
        contextHolder.set(ctx);
    }

    public void addStep(ActRecord.ReasoningStep step) {
        TraceContext ctx = contextHolder.get();
        if (ctx != null) {
            ctx.steps.add(step); // ✅ 直接 add 到 list
        }
    }

    public ActRecord.ReasoningTrace endTrace(String finalAnswer) {
        TraceContext ctx = contextHolder.get();
        if (ctx == null) {
            throw new IllegalStateException("Trace not started!");
        }
        ActRecord.ReasoningTrace trace = ActRecord.ReasoningTrace.builder()
                .traceId(ctx.traceId)
                .userId(ctx.userId)
                .userQuery(ctx.userQuery)
                .steps(new ArrayList<>(ctx.steps)) // 防御性拷贝
                .finalAnswer(finalAnswer)
                .startTime(ctx.startTime)
                .endTime(Instant.now())
                .build();

        contextHolder.remove(); // 清理 ThreadLocal
        saveTraceAsync(trace);
        return trace;
    }

    private void saveTraceAsync(ActRecord.ReasoningTrace trace) {
        // TODO: 异步保存到 DB
        System.out.println("Saving trace: " + trace.traceId());
    }
}