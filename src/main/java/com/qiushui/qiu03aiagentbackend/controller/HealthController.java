package com.qiushui.qiu03aiagentbackend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author qiu
 * @version 1.0
 * @className HealthController
 * @packageName com.qiushui.qiu03aiagentbackend.controller
 * @Description
 * @date 2025/11/13 16:13
 * @since 1.0
 */
@RestController
@RequestMapping("/health")
public class HealthController {
    @RequestMapping("")
    public String health() {
        return "OK";
    }
}
