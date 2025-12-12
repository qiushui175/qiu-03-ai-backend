package com. qiushui.qiu03aiagentbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className CommandToolConfig
 * @packageName com.qiushui. qiu03aiagentbackend.config
 * @Description Configuration for Windows Command Tool
 * @date 2025/12/12 18:35
 * @since 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "command-tool")
public class CommandToolConfig {

    /**
     * 命令执行超时时间（秒）
     */
    private int timeout = 30;

    /**
     * 是否启用命令工具
     */
    private boolean enabled = true;

    /**
     * 是否启用PowerShell
     */
    private boolean powershellEnabled = true;

    /**
     * 额外的危险命令黑名单
     */
    private List<String> additionalDangerousCommands = new ArrayList<>();

    /**
     * 允许的命令白名单（如果设置，只允许执行白名单中的命令）
     */
    private List<String> allowedCommands = new ArrayList<>();

    /**
     * 最大输出长度（字符数，0表示无限制）
     */
    private int maxOutputLength = 10000;

    // Getters and Setters
    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isPowershellEnabled() {
        return powershellEnabled;
    }

    public void setPowershellEnabled(boolean powershellEnabled) {
        this.powershellEnabled = powershellEnabled;
    }

    public List<String> getAdditionalDangerousCommands() {
        return additionalDangerousCommands;
    }

    public void setAdditionalDangerousCommands(List<String> additionalDangerousCommands) {
        this.additionalDangerousCommands = additionalDangerousCommands;
    }

    public List<String> getAllowedCommands() {
        return allowedCommands;
    }

    public void setAllowedCommands(List<String> allowedCommands) {
        this.allowedCommands = allowedCommands;
    }

    public int getMaxOutputLength() {
        return maxOutputLength;
    }

    public void setMaxOutputLength(int maxOutputLength) {
        this.maxOutputLength = maxOutputLength;
    }
}