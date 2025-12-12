package com.qiushui.qiu03aiagentbackend.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className FileOperationToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2025/12/12 17:45
 * @since 1.0
 */
class FileOperationToolTest {

    @Test
    void readFile() {
        // 测试工具api
        FileOperationTool fileOperationTool = new FileOperationTool();
        String content = fileOperationTool.readFile("test.txt");
        System.out.println("File content: " + content);
    }

    @Test
    void writeFile() {
        // 测试工具api
        FileOperationTool fileOperationTool = new FileOperationTool();
        String result = fileOperationTool.writeFile("test.txt", "Hello, this is a test file.");
        System.out.println("Write result: " + result);
    }
}