package com.qiushui.qiu03aiagentbackend.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.qiushui.qiu03aiagentbackend.constant.FileConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * @author qiu
 * @version 1.0
 * @className FileSaveTool
 * @packageName com.qiushui. qiu03aiagentbackend.tools
 * @Description AI文件保存工具 - 从URL下载文件并保存到本地
 * @date 2025/12/12 18:45
 * @since 1.0
 */
@Component
@Slf4j
public class DownloadFileTool {

    private static final String FILE_SAVE_PATH = FileConstant.FILE_SAVE_PATH + "/download";

    @Tool(description = "Download a file from URL and save it to local storage.  " +
            "Supports HTTP/HTTPS URLs for images, documents, videos, etc.")
    public String saveFile(
            @ToolParam(description = "The URL of the file to download (e.g., 'https://example.com/file.pdf')")
            String url,
            @ToolParam(description = "The name to save the file as (e.g., 'document.pdf', 'image.jpg')")
            String fileName) {

        // 参数验证
        if (url == null || url.trim().isEmpty()) {
            return "❌ 错误：URL不能为空";
        }

        if (fileName == null || fileName.trim().isEmpty()) {
            return "❌ 错误：文件名不能为空";
        }

        url = url.trim();
        fileName = fileName.trim();

        log.info("开始下载文件 - URL: {}, 文件名: {}", url, fileName);

        try {
            // 确保下载目录存在
            FileUtil.mkdir(FILE_SAVE_PATH);

            // 构建完整的文件保存路径
            String fullPath = FILE_SAVE_PATH + File.separator + fileName;

            // 检查文件是否已存在
            if (FileUtil.exist(fullPath)) {
                log.warn("文件已存在，将被覆盖:  {}", fullPath);
            }

            // 使用 Hutool 下载文件
            long size = HttpUtil.downloadFile(url, fullPath);

            // 格式化文件大小
            String fileSize = formatFileSize(size);

            log.info("文件下载成功 - 路径: {}, 大小:  {}", fullPath, fileSize);

            return String.format("""
                    ✅ 文件下载成功
                    ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                    📁 文件名: %s
                    🔗 下载地址:  %s
                    💾 保存路径: %s
                    📊 文件大小: %s
                    ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                    """, fileName, url, fullPath, fileSize);

        } catch (Exception e) {
            log.error("文件下载失败 - URL: {}, 文件名: {}", url, fileName, e);
            return String.format("""
                    ❌ 文件下载失败
                    ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                    📁 文件名: %s
                    🔗 URL: %s
                    ❌ 错误信息: %s
                    ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                    💡 提示: 请检查URL是否有效，网络是否正常
                    """, fileName, url, e.getMessage());
        }
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / 1024.0 / 1024.0);
        } else {
            return String.format("%.2f GB", size / 1024.0 / 1024.0 / 1024.0);
        }
    }
}