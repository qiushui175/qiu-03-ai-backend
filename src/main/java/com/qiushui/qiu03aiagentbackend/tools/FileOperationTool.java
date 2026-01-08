package com.qiushui.qiu03aiagentbackend.tools;

import cn.hutool.core.io.FileUtil;
import com.qiushui.qiu03aiagentbackend.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className FileOperationTool
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description
 * @date 2025/12/12 17:40
 * @since 1.0
 */
@Component
public class FileOperationTool {

    private static final String FILE_SAVE_PATH = FileConstant.FILE_SAVE_PATH + "/file";


    /**
     * 通过spring ai api 来保存文件，注解式方法
     */
    @Tool(description = "read content from a file")
    public String readFile(@ToolParam(description = "the file name") String fileName) {
        // 读取文件内容并返回
        // 实现
        String filePath = FILE_SAVE_PATH + "/" + fileName;
        // 读取文件内容的逻辑
        try{
            return FileUtil.readUtf8String(filePath);
        }catch (Exception e){
            return "Error reading file: " + e.getMessage();
        }
    }

    /**
     * 写文件
     */
    @Tool(description = "write content to a file")
    public String writeFile(@ToolParam(description = "the file name") String fileName,
                            @ToolParam(description = "the content to write") String content) {
        // 写入文件内容并返回确认信息
        // 实现
        String filePath = FILE_SAVE_PATH + "/" + fileName;
        try{
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully: " + filePath;
        }catch (Exception e){
            return "Error writing file: " + e.getMessage();
        }
    }
}
