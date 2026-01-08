package com.qiushui.qiu03aiagentbackend.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * @author qiu
 * @version 1.0
 * @className ReActAgent
 * @packageName com.qiushui.qiu03aiagentbackend.agent
 * @Description
 * @date 2026/1/7 20:58
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{
    public abstract boolean think();

    public abstract String act();

    @Override
    public String step(){
        boolean thought = think();
        if(!thought){
            this.setState(AgentState.FINISHED);
            return "Agent has finished its task.";
        }
        String actionOutput = act();
        return actionOutput;
    }
}
