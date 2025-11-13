package com.qiushui.qiu03aiagentbackend.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;

/**
 * @author qiu
 * @version 1.0
 * @className MyLoggerAdvisor
 * @packageName com.qiushui.qiu03aiagentbackend.advisor
 * @Description
 * @date 2025/11/13 19:37
 * @since 1.0
 */

@Slf4j
public class MyLoggerAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 前置处理
        advisedRequest = before(advisedRequest);

        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);

        // 后置处理
        after(advisedResponse);
        return advisedResponse;
    }

    private void after(AdvisedResponse advisedResponse) {
        log.info("MyLoggerAdvisor after advisedResponse: {}", advisedResponse.response().getResult().getOutput().getText());
    }

    private AdvisedRequest before(AdvisedRequest advisedRequest) {
        log.info("MyLoggerAdvisor before advisedRequest: {}", advisedRequest.userText());
        return advisedRequest;
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        // 前置处理
        advisedRequest = before(advisedRequest);

        Flux<AdvisedResponse> responseFlux = chain.nextAroundStream(advisedRequest);

        // 后置处理
        return new MessageAggregator().aggregateAdvisedResponse(responseFlux, this::after);
    }

    @Override
    public String getName() {
        return "qiu-ai-agent-logger-advisor";
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
