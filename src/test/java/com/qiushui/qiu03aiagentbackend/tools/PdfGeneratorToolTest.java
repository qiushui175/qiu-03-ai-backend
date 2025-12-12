package com.qiushui.qiu03aiagentbackend.tools;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author qiu
 * @version 1.0
 * @className PdfGeneratorToolTest
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description PDF生成工具测试
 * @date 2025/12/12 19:05
 * @since 1.0
 */
@SpringBootTest
public class PdfGeneratorToolTest {

    @Autowired
    private PdfGeneratorTool pdfGeneratorTool;

    @Test
    public void testGenerateSimplePdf() {
        String result = pdfGeneratorTool. generatePdf(
                "测试文档.pdf",
                "这是一个测试标题",
                "这是PDF的内容，支持中文。\n\n这是第二段内容。\n\n这是第三段内容，测试换行功能。"
        );
        System.out.println(result);
    }

    @Test
    public void testGenerateFormattedPdf() {
        String content = """
                # 项目概述
                这是一个AI助手项目，支持多种功能。
                
                ## 主要功能
                - 文件下载
                - PDF生成
                - 命令执行
                
                ## 技术栈
                本项目使用以下技术：
                - Spring Boot
                - Spring AI
                - iText PDF
                
                # 总结
                这是一个功能强大的AI助手系统。
                """;

        String result = pdfGeneratorTool.generatePdf(
                "格式化文档.pdf",
                "AI助手项目文档",
                content
        );
        System.out.println(result);
    }

    @Test
    public void testGenerateTablePdf() {
        String result = pdfGeneratorTool.generateTablePdf(
                "员工名单.pdf",
                "公司员工信息表",
                "姓名,年龄,部门,职位",
                "张三,28,技术部,工程师;李四,32,市场部,经理;王五,25,人事部,专员"
        );
        System.out.println(result);
    }
}