package com.qiushui.qiu03aiagentbackend.controller;

import com.qiushui.qiu03aiagentbackend.app.GourmetApp;
import com.qiushui.qiu03aiagentbackend.service.TraceCollector;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

/**
 * @author qiu
 * @version 1.0
 * @className AiController
 * @packageName com.qiushui.qiu03aiagentbackend.controller
 * @Description
 * @date 2026/1/8 17:08
 * @since 1.0
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private GourmetApp gourmetApp;

    @Resource
    private TraceCollector traceCollector;

    @GetMapping("/gourmet/chat/sync")
    public String chatSync(String message, String chatId) {
        return gourmetApp.doChat(message, chatId);
    }


    @GetMapping(value = "/gourmet/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatSse(String message, String chatId) {
        return gourmetApp.doChatStream(message, chatId);
    }

    @GetMapping(value = "/gourmet/chat/sse_emitter")
    public SseEmitter chatSseEmitter(String message, String chatId) {
        SseEmitter emitter = new SseEmitter(180_000L); // 3分钟超时

        gourmetApp.doChatStream(message, chatId).subscribe(
                chunk -> {
                    try {
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                },
                error -> emitter.completeWithError(error),
                () -> emitter.complete()
        );
        return emitter;
    }

    @GetMapping(value = "/gourmet/chat/sse_emitter_record", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatSseEmitterRecord(String message, String chatId) {
        SseEmitter emitter = new SseEmitter(180_000L);

        // 启动 trace
        traceCollector.startTrace(chatId, message);

        StringBuilder fullResponse = new StringBuilder();

        gourmetApp.doChatStreamForQiuManus(message, chatId)
                .doOnNext(chunk -> {
                    fullResponse.append(chunk);
                    try {
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                })
                .doOnComplete(() -> {
                    traceCollector.endTrace(fullResponse.toString()); // ✅ 此时 steps 已由 Agent 记录完整
                    emitter.complete();
                })
                .doOnError(error -> {
                    traceCollector.endTrace("Error: " + error.getMessage());
                    emitter.completeWithError(error);
                })
                .subscribe();

        return emitter;
    }
}
