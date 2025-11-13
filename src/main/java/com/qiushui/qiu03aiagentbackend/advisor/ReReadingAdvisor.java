package com.qiushui.qiu03aiagentbackend.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom ReReadingAdvisor implementation.
 */
@Slf4j
public class ReReadingAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        return chain.nextAroundCall(this.before(advisedRequest));
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        return chain.nextAroundStream(this.before(advisedRequest));
    }

    private AdvisedRequest before(AdvisedRequest advisedRequest) {
        Map<String, Object> advisedUserParam = new HashMap<>(advisedRequest.userParams());
        advisedUserParam.put("req2_input_query", advisedRequest.userText());

        return AdvisedRequest.from(advisedRequest).userText("""
                {req2_input_query}
                Read the question again: {req2_input_query}
                """).userParams(advisedUserParam).build();
    }

    @Override
    public String getName() {
        return "re-reading-advisor";
    }

    @Override
    public int getOrder() {
        return 200; // Define the order of this advisor
    }
}