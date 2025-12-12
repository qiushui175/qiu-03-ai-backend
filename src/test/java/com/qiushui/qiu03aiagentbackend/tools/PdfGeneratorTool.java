package com.qiushui.qiu03aiagentbackend.tools;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.List;
import com.itextpdf.layout.element.ListItem;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.qiushui.qiu03aiagentbackend.constant.FileConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * @author qiu
 * @version 1.0
 * @className PdfGeneratorTool
 * @packageName com.qiushui. qiu03aiagentbackend.tools
 * @Description AI PDF生成工具 - 支持中文内容生成PDF文件
 * @date 2025/12/12 19:00
 * @since 1.0
 */
@Slf4j
@Component
public class PdfGeneratorTool {

    private static final String PDF_SAVE_PATH = FileConstant.FILE_SAVE_PATH + "/pdf";

    // Windows系统中文字体路径
    private static final String FONT_PATH = "C:/Windows/Fonts/simhei.ttf"; // 黑体
    // 备用字体路径
    private static final String FONT_PATH_BACKUP = "C:/Windows/Fonts/simsun.ttc"; // 宋体

    @Tool(description = "Generate a professional PDF file with title and content.  Supports Chinese characters, " +
            "automatic formatting, and beautiful layout.")
    public String generatePdf(
            @ToolParam(description = "The file name for the PDF (e.g., 'report.pdf')")
            String fileName,
            @ToolParam(description = "The title of the PDF document")
            String title,
            @ToolParam(description = "The main content of the PDF (supports Chinese and multiple paragraphs)")
            String content) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return "错误：文件名不能为空";
        }

        if (title == null || title.trim().isEmpty()) {
            title = "未命名文档";
        }

        if (content == null || content.trim().isEmpty()) {
            return "错误：PDF内容不能为空";
        }

        // 移除内容中的emoji和特殊符号
        title = removeEmoji(title);
        content = removeEmoji(content);

        fileName = sanitizeFileName(fileName.trim());
        if (!fileName.toLowerCase().endsWith(".pdf")) {
            fileName += ".pdf";
        }

        log.info("开始生成PDF - 文件名: {}, 标题: {}", fileName, title);

        try {
            File dir = new File(PDF_SAVE_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fullPath = PDF_SAVE_PATH + File.separator + fileName;

            if (new File(fullPath).exists()) {
                fileName = generateUniqueFileName(fileName);
                fullPath = PDF_SAVE_PATH + File.separator + fileName;
                log.info("文件已存在，使用新文件名: {}", fileName);
            }

            PdfWriter writer = new PdfWriter(fullPath);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // 使用Windows系统字体
            PdfFont font = loadChineseFont();
            document.setFont(font);

            // 添加标题
            Paragraph titleParagraph = new Paragraph(title)
                    .setFont(font)
                    .setFontSize(24)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(new DeviceRgb(0, 102, 204))
                    .setMarginBottom(20);
            document.add(titleParagraph);

            // 添加分隔线
            document.add(new Paragraph("=".repeat(60))
                    .setFont(font)
                    .setFontColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10));

            // 添加生成时间
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss"));
            Paragraph timeParagraph = new Paragraph("生成时间:  " + timestamp)
                    .setFont(font)
                    .setFontSize(10)
                    .setFontColor(ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(30);
            document.add(timeParagraph);

            // 处理内容（支持标题、列表等格式）
            processContent(document, font, content);

            // 添加页脚
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("=".repeat(60))
                    .setFont(font)
                    .setFontColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("本文档由AI自动生成")
                    .setFont(font)
                    .setFontSize(9)
                    .setFontColor(ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.CENTER));

            document.close();

            File pdfFile = new File(fullPath);
            String fileSize = formatFileSize(pdfFile.length());

            log.info("PDF生成成功 - 路径: {}, 大小: {}", fullPath, fileSize);

            return String.format("""
                            PDF生成成功
                            ==========================================
                            文件名: %s
                            标题: %s
                            保存路径: %s
                            文件大小: %s
                            生成时间: %s
                            ==========================================
                            支持的格式: 
                               - 使用 # 创建一级标题
                               - 使用 ## 创建二级标题
                               - 使用 - 或 * 创建列表
                               - 空行会产生段落间隔
                            """,
                    fileName,
                    title,
                    fullPath,
                    fileSize,
                    timestamp);

        } catch (Exception e) {
            log.error("PDF生成失败 - 文件名: {}, 标题: {}", fileName, title, e);
            return String.format("""
                            PDF生成失败
                            ==========================================
                            文件名: %s
                            标题: %s
                            错误信息: %s
                            ==========================================
                            """,
                    fileName,
                    title,
                    e.getMessage());
        }
    }

    @Tool(description = "Generate a table-based PDF report.  Useful for creating structured data reports.")
    public String generateTablePdf(
            @ToolParam(description = "The file name for the PDF")
            String fileName,
            @ToolParam(description = "The title of the report")
            String title,
            @ToolParam(description = "Table headers, separated by commas (e.g., '姓名,年龄,城市')")
            String headers,
            @ToolParam(description = "Table rows, each row separated by semicolon, cells by comma (e.g., '张三,25,北京;李四,30,上海')")
            String rows) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return "错误：文件名不能为空";
        }

        if (title == null || title.trim().isEmpty()) {
            title = "未命名表格";
        }

        fileName = sanitizeFileName(fileName.trim());
        if (!fileName.toLowerCase().endsWith(".pdf")) {
            fileName += ".pdf";
        }

        log.info("开始生成表格PDF - 文件名: {}, 标题: {}", fileName, title);

        try {
            File dir = new File(PDF_SAVE_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fullPath = PDF_SAVE_PATH + File.separator + fileName;

            if (new File(fullPath).exists()) {
                fileName = generateUniqueFileName(fileName);
                fullPath = PDF_SAVE_PATH + File.separator + fileName;
            }

            PdfWriter writer = new PdfWriter(fullPath);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont font = loadChineseFont();
            document.setFont(font);

            // 标题
            Paragraph titleParagraph = new Paragraph(title)
                    .setFont(font)
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(30);
            document.add(titleParagraph);

            // 创建表格
            String[] headerArray = headers.split(",");
            Table table = new Table(UnitValue.createPercentArray(headerArray.length))
                    .useAllAvailableWidth();

            // 添加表头
            for (String header : headerArray) {
                table.addHeaderCell(new Paragraph(header.trim())
                        .setFont(font)
                        .setBold()
                        .setFontColor(ColorConstants.WHITE)
                        .setBackgroundColor(new DeviceRgb(0, 102, 204))
                        .setTextAlignment(TextAlignment.CENTER));
            }

            // 添加数据行
            String[] rowArray = rows.split(";");
            for (String row : rowArray) {
                String[] cells = row.split(",");
                for (String cell : cells) {
                    table.addCell(new Paragraph(cell.trim())
                            .setFont(font)
                            .setTextAlignment(TextAlignment.CENTER));
                }
            }

            document.add(table);
            document.close();

            File pdfFile = new File(fullPath);
            String fileSize = formatFileSize(pdfFile.length());

            log.info("表格PDF生成成功 - 路径:  {}", fullPath);

            return String.format("""
                            表格PDF生成成功
                            ==========================================
                            文件名: %s
                            标题: %s
                            保存路径: %s
                            文件大小:  %s
                            ==========================================
                            """,
                    fileName,
                    title,
                    fullPath,
                    fileSize);

        } catch (Exception e) {
            log.error("表格PDF生成失败", e);
            return "PDF生成失败:  " + e.getMessage();
        }
    }

    /**
     * 处理内容，支持多种格式
     */
    private void processContent(Document document, PdfFont font, String content) {
        String[] lines = content.split("\n");
        java.util.List<String> listItems = new ArrayList<>();
        boolean inList = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();

            // 空行：添加段落间隔
            if (line.isEmpty()) {
                // 如果正在处理列表，先完成列表
                if (inList && !listItems.isEmpty()) {
                    addList(document, font, listItems);
                    listItems.clear();
                    inList = false;
                }
                // 添加空行间隔
                document.add(new Paragraph(" ").setFontSize(6));
                continue;
            }

            // 一级标题（以# 开头）
            if (line.startsWith("# ")) {
                // 完成之前的列表
                if (inList && !listItems.isEmpty()) {
                    addList(document, font, listItems);
                    listItems.clear();
                    inList = false;
                }

                Paragraph heading = new Paragraph(line.substring(2))
                        .setFont(font)
                        .setFontSize(18)
                        .setBold()
                        .setFontColor(new DeviceRgb(51, 51, 51))
                        .setMarginTop(15)
                        .setMarginBottom(10);
                document.add(heading);
                continue;
            }

            // 二级标题（以## 开头）
            if (line.startsWith("## ")) {
                // 完成之前的列表
                if (inList && !listItems.isEmpty()) {
                    addList(document, font, listItems);
                    listItems.clear();
                    inList = false;
                }

                Paragraph subheading = new Paragraph(line.substring(3))
                        .setFont(font)
                        .setFontSize(14)
                        .setBold()
                        .setFontColor(new DeviceRgb(102, 102, 102))
                        .setMarginTop(10)
                        .setMarginBottom(8);
                document.add(subheading);
                continue;
            }

            // 三级标题（以### 开头）
            if (line.startsWith("### ")) {
                // 完成之前的列表
                if (inList && !listItems.isEmpty()) {
                    addList(document, font, listItems);
                    listItems.clear();
                    inList = false;
                }

                Paragraph subheading2 = new Paragraph(line.substring(4))
                        .setFont(font)
                        .setFontSize(12)
                        .setBold()
                        .setFontColor(new DeviceRgb(128, 128, 128))
                        .setMarginTop(8)
                        .setMarginBottom(6);
                document.add(subheading2);
                continue;
            }

            // 列表项（以- 或 * 开头）
            if (line.startsWith("- ") || line.startsWith("* ")) {
                inList = true;
                listItems.add(line.substring(2));
                continue;
            }

            // 普通段落
            // 如果之前在处理列表，先完成列表
            if (inList && !listItems.isEmpty()) {
                addList(document, font, listItems);
                listItems.clear();
                inList = false;
            }

            Paragraph paragraph = new Paragraph(line)
                    .setFont(font)
                    .setFontSize(12)
                    .setMarginBottom(8)
                    .setTextAlignment(TextAlignment.JUSTIFIED)
                    .setFirstLineIndent(24); // 首行缩进
            document.add(paragraph);
        }

        // 处理最后可能未完成的列表
        if (inList && !listItems.isEmpty()) {
            addList(document, font, listItems);
        }
    }

    /**
     * 添加列表到文档
     */
    private void addList(Document document, PdfFont font, java.util.List<String> items) {
        List list = new List()
                .setFont(font)
                .setFontSize(12)
                .setMarginBottom(10)
                .setMarginLeft(20);

        for (String item : items) {
            list.add(new ListItem(item));
        }

        document.add(list);
    }

    /**
     * 加载中文字体
     */
    private PdfFont loadChineseFont() throws Exception {
        // 尝试加载黑体
        File fontFile = new File(FONT_PATH);
        if (fontFile.exists()) {
            log.info("使用字体: {}", FONT_PATH);
            return PdfFontFactory.createFont(FONT_PATH, PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
        }

        // 尝试加载宋体
        fontFile = new File(FONT_PATH_BACKUP);
        if (fontFile.exists()) {
            log.info("使用字体: {}", FONT_PATH_BACKUP);
            return PdfFontFactory.createFont(FONT_PATH_BACKUP + ",0", PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
        }

        // 如果都不存在，抛出异常
        throw new Exception("未找到中文字体文件，请确保Windows系统fonts目录下有simhei.ttf或simsun.ttc");
    }

    /**
     * 移除emoji和特殊字符
     */
    private String removeEmoji(String text) {
        if (text == null) {
            return "";
        }
        // 移除emoji表情
        return text.replaceAll("[^\\p{L}\\p{N}\\p{P}\\p{Z}\\p{Sc}\\p{Sm}\\p{Sk}\\p{So}\\p{Pc}]", "")
                .replaceAll("[\\p{So}]", "");
    }

    /**
     * 清理文件名，移除非法字符
     */
    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[\\\\/: *?\"<>|]", "_");
    }

    /**
     * 生成唯一的文件名
     */
    private String generateUniqueFileName(String fileName) {
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        String ext = fileName.substring(fileName.lastIndexOf('.'));
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return baseName + "_" + timestamp + ext;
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