package com.qiushui.qiu03aiagentbackend.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author qiu
 * @version 1.0
 * @className WindowsCommandTool
 * @packageName com.qiushui. qiu03aiagentbackend.tools
 * @Description A tool for executing Windows command line commands safely.
 * @date 2025/12/12 18:30
 * @since 1.0
 */
@Component
@Slf4j
public class WinTerminalTool {

    // 命令执行超时时间（秒）
    private static final int COMMAND_TIMEOUT = 30;

    // 危险命令黑名单
    private static final List<String> DANGEROUS_COMMANDS = Arrays.asList(
            "format", "del", "rmdir", "rd", "shutdown", "restart",
            "taskkill", "reg delete", "diskpart", "fdisk"
    );

    @Tool(description = "Execute Windows command line commands and return the output.  " +
            "Supports commands like: dir (list files), ipconfig (network info), " +
            "systeminfo (system information), ping (network test), etc.")
    public String executeCommand(
            @ToolParam(description = "The Windows command to execute (e.g., 'dir', 'ipconfig', 'systeminfo')")
            String command) {

        if (command == null || command.trim().isEmpty()) {
            return "错误：命令不能为空";
        }

        command = command.trim();
        log.info("准备执行命令: {}", command);

        // 安全检查
        if (isDangerousCommand(command)) {
            log.warn("拒绝执行危险命令: {}", command);
            return "错误：出于安全考虑，此命令被禁止执行。禁止的命令包括：format, del, rmdir, shutdown 等危险操作。";
        }

        try {
            // 执行命令并返回结果
            CommandResult result = runCommand(command);

            if (result.isSuccess()) {
                return formatSuccessOutput(command, result);
            } else {
                return formatErrorOutput(command, result);
            }

        } catch (Exception e) {
            log.error("执行命令时发生异常:  {}", command, e);
            return String.format("错误：执行命令时发生异常\n命令: %s\n异常信息: %s",
                    command, e.getMessage());
        }
    }

    @Tool(description = "Execute PowerShell commands and return the output. " +
            "Useful for more advanced Windows operations.")
    public String executePowerShell(
            @ToolParam(description = "The PowerShell command to execute")
            String psCommand) {

        if (psCommand == null || psCommand.trim().isEmpty()) {
            return "错误：PowerShell命令不能为空";
        }

        psCommand = psCommand.trim();
        log.info("准备执行PowerShell命令: {}", psCommand);

        // 安全检查
        if (isDangerousCommand(psCommand)) {
            log.warn("拒绝执行危险的PowerShell命令: {}", psCommand);
            return "错误：出于安全考虑，此命令被禁止执行。";
        }

        try {
            // 构建PowerShell命令
            String fullCommand = String.format("powershell.exe -Command \"%s\"",
                    psCommand.replace("\"", "\\\""));

            CommandResult result = runCommand(fullCommand);

            if (result.isSuccess()) {
                return formatSuccessOutput(psCommand, result);
            } else {
                return formatErrorOutput(psCommand, result);
            }

        } catch (Exception e) {
            log.error("执行PowerShell命令时发生异常: {}", psCommand, e);
            return String.format("错误：执行PowerShell命令时发生异常\n命令: %s\n异常信息: %s",
                    psCommand, e.getMessage());
        }
    }

    @Tool(description = "Get a list of safe and commonly used Windows commands with descriptions")
    public String getAvailableCommands() {
        return """
                常用Windows命令列表：
                                
                📁 文件和目录操作：
                - dir [路径]          :  列出目录内容
                - tree [路径]         : 显示目录树结构
                - type 文件名         : 显示文件内容
                - find "文本" 文件名  : 在文件中搜索文本
                - where 命令名        : 查找命令位置
                                
                🌐 网络相关：
                - ipconfig           : 显示网络配置
                - ping 主机          : 测试网络连接
                - tracert 主机       : 跟踪路由
                - netstat           : 显示网络连接状态
                - nslookup 域名     : DNS查询
                                
                💻 系统信息：
                - systeminfo        : 显示详细系统信息
                - hostname          : 显示计算机名
                - ver               : 显示Windows版本
                - tasklist          : 列出运行中的进程
                - wmic cpu get name :  显示CPU信息
                - wmic memorychip get capacity : 显示内存信息
                                
                📊 磁盘和卷：
                - vol               : 显示卷标和序列号
                - wmic logicaldisk get name,size,freespace : 显示磁盘空间
                                
                🔍 其他实用命令：
                - echo 文本         : 显示文本
                - date /t           : 显示当前日期
                - time /t           :  显示当前时间
                - set               : 显示环境变量
                - path              : 显示PATH环境变量
                                
                ⚠️  注意：危险命令（如 format, del, shutdown 等）已被禁用以确保系统安全。
                """;
    }

    /**
     * 执行命令并返回结果
     */
    private CommandResult runCommand(String command) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder();

        // 使用cmd.exe执行命令
        processBuilder.command("cmd.exe", "/c", command);
        processBuilder.redirectErrorStream(false);

        Process process = processBuilder.start();

        // 读取标准输出
        StringBuilder output = new StringBuilder();
        StringBuilder errorOutput = new StringBuilder();

        // 使用GBK编码读取中文输出（Windows中文系统默认编码）
        Charset charset = Charset.forName("GBK");

        // 读取标准输出流
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), charset))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        // 读取错误输出流
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), charset))) {
            String line;
            while ((line = reader.readLine()) != null) {
                errorOutput.append(line).append("\n");
            }
        }

        // 等待进程完成，设置超时
        boolean finished = process.waitFor(COMMAND_TIMEOUT, TimeUnit.SECONDS);

        if (!finished) {
            process.destroyForcibly();
            throw new Exception("命令执行超时（超过" + COMMAND_TIMEOUT + "秒）");
        }

        int exitCode = process.exitValue();

        return new CommandResult(
                exitCode == 0,
                exitCode,
                output.toString(),
                errorOutput.toString()
        );
    }

    /**
     * 检查是否为危险命令
     */
    private boolean isDangerousCommand(String command) {
        String lowerCommand = command.toLowerCase();

        for (String dangerous : DANGEROUS_COMMANDS) {
            if (lowerCommand.contains(dangerous)) {
                return true;
            }
        }

        // 检查是否包含管道符后的危险命令
        if (lowerCommand.contains("|") || lowerCommand.contains("&") ||
                lowerCommand.contains(">") && lowerCommand.contains("del")) {
            return true;
        }

        return false;
    }

    /**
     * 格式化成功输出
     */
    private String formatSuccessOutput(String command, CommandResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("✅ 命令执行成功\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("📝 执行的命令: ").append(command).append("\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("📤 输出结果:\n\n");

        String output = result.getOutput();
        if (output != null && !output.trim().isEmpty()) {
            sb.append(output);
        } else {
            sb.append("(命令执行成功，但没有输出内容)");
        }

        // 如果有错误输出（某些命令会将信息输出到stderr）
        String errorOutput = result.getErrorOutput();
        if (errorOutput != null && !errorOutput.trim().isEmpty()) {
            sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            sb.append("⚠️  错误/警告信息:\n").append(errorOutput);
        }

        return sb.toString();
    }

    /**
     * 格式化错误输出
     */
    private String formatErrorOutput(String command, CommandResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("❌ 命令执行失败\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("📝 执行的命令: ").append(command).append("\n");
        sb.append("🔢 退出代码: ").append(result.getExitCode()).append("\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

        String errorOutput = result.getErrorOutput();
        if (errorOutput != null && !errorOutput.trim().isEmpty()) {
            sb.append("❌ 错误信息:\n").append(errorOutput).append("\n");
        }

        String output = result.getOutput();
        if (output != null && !output.trim().isEmpty()) {
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            sb.append("📤 标准输出:\n").append(output);
        }

        return sb.toString();
    }

    /**
     * 命令执行结果内部类
     */
    private static class CommandResult {
        private final boolean success;
        private final int exitCode;
        private final String output;
        private final String errorOutput;

        public CommandResult(boolean success, int exitCode, String output, String errorOutput) {
            this.success = success;
            this.exitCode = exitCode;
            this.output = output;
            this.errorOutput = errorOutput;
        }

        public boolean isSuccess() {
            return success;
        }

        public int getExitCode() {
            return exitCode;
        }

        public String getOutput() {
            return output;
        }

        public String getErrorOutput() {
            return errorOutput;
        }
    }
}