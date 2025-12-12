package com.qiushui.qiu03aiagentbackend.tools;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation. Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api. Assertions.*;

/**
 * @author qiu
 * @version 1.0
 * @className WinTerminalToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description Test for WinTerminalTool
 * @date 2025/12/12 18:40
 * @since 1.0
 */
@SpringBootTest
public class TerminalTest {

    @Autowired
    private WinTerminalTool commandTool;

    @Test
    public void testSimpleCommand() {
        String result = commandTool.executeCommand("echo Hello World");
        assertNotNull(result);
        assertTrue(result.contains("Hello World"));
        System.out.println("Test Echo Result:\n" + result);
    }

    @Test
    public void testDirectoryListing() {
        String result = commandTool.executeCommand("dir");
        assertNotNull(result);
        assertTrue(result.contains("✅") || result.contains("目录"));
        System.out. println("Test Dir Result:\n" + result);
    }

    @Test
    public void testSystemInfo() {
        String result = commandTool.executeCommand("systeminfo");
        assertNotNull(result);
        System.out.println("Test SystemInfo Result:\n" + result);
    }

    @Test
    public void testDangerousCommand() {
        String result = commandTool.executeCommand("format c:");
        assertNotNull(result);
        assertTrue(result.contains("错误") || result.contains("禁止"));
        System.out.println("Test Dangerous Command Result:\n" + result);
    }

    @Test
    public void testEmptyCommand() {
        String result = commandTool.executeCommand("");
        assertNotNull(result);
        assertTrue(result.contains("错误"));
        System.out.println("Test Empty Command Result:\n" + result);
    }

    @Test
    public void testPowerShell() {
        String result = commandTool.executePowerShell("Get-Date");
        assertNotNull(result);
        System.out.println("Test PowerShell Result:\n" + result);
    }

    @Test
    public void testGetAvailableCommands() {
        String result = commandTool. getAvailableCommands();
        assertNotNull(result);
        assertTrue(result.contains("dir"));
        assertTrue(result.contains("ipconfig"));
        System.out.println("Available Commands:\n" + result);
    }
}