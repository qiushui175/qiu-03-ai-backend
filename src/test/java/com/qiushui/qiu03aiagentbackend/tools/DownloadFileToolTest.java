package com.qiushui.qiu03aiagentbackend.tools;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author qiu
 * @version 1.0
 * @className FileSaveToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description 文件保存工具测试
 * @date 2025/12/12 18:50
 * @since 1.0
 */
@SpringBootTest
public class DownloadFileToolTest {

    @Autowired
    private DownloadFileTool fileSaveTool;

    @Test
    public void testSaveFile() {
        // 测试下载图片
        String result = fileSaveTool.saveFile(
                "https://www.baidu.com/img/PCtm_d9c8750bed0b3c7d089fa7d55720d6cf.png",
                "baidu_logo.png"
        );
        System.out.println(result);
    }

    @Test
    public void testSaveFileWithInvalidUrl() {
        String result = fileSaveTool.saveFile(
                "https://invalid-url-12345.com/file.pdf",
                "test.pdf"
        );
        System.out.println(result);
    }

    @Test
    public void testSaveFileWithEmptyUrl() {
        String result = fileSaveTool.saveFile("", "test.txt");
        System.out.println(result);
    }
}