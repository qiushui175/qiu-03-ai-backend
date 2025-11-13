package com.qiushui.qiu03aiagentbackend.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author qiu
 * @version 1.0
 * @className AliyunConfig
 * @packageName com.qiushui.qiu03aiagentbackend.config
 * @Description
 * @date 2025/11/13 16:24
 * @since 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "aliyun")
@Data
public class AliyunConfig {
    private String accessKeySecret;
}
