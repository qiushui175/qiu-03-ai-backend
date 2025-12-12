package com.qiushui.qiu03aiagentbackend.tools;

import com.qiushui.qiu03aiagentbackend.app.GourmetApp;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author qiu
 * @version 1.0
 * @className GourmetAppToolsTest
 * @packageName com.qiushui. qiu03aiagentbackend.service
 * @Description AI美食助手工具测试类
 * @date 2025/12/12 20:00
 * @since 1.0
 */
@SpringBootTest
public class ChatServiceToolsTest {

    @Resource
    private GourmetApp gourmetApp;

    private static final String TEST_CHAT_ID = "food-test-session-001";

    // ============================================
    // 1. 文件操作工具测试 (FileOperationTool)
    // ============================================

    @Test
    public void testWriteRecipeToFile() {
        System.out.println("========== 测试：写入菜谱到文件 ==========");
        String userInput = "请帮我把这个宫保鸡丁的菜谱写入到文件gongbao_chicken.txt中：\n" +
                "材料：鸡胸肉300g、花生米50g、干辣椒10个、花椒适量\n" +
                "步骤：1. 鸡肉切丁腌制 2. 热油炒花生 3. 炒鸡丁 4. 加调料翻炒";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复:  " + response);
        System.out.println("\n");
    }

    @Test
    public void testReadRecipeFromFile() {
        System.out.println("========== 测试：读取菜谱文件 ==========");
        String userInput = "请读取gongbao_chicken. txt文件的内容，告诉我宫保鸡丁怎么做";
        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testSaveShoppingList() {
        System.out.println("========== 测试：保存购物清单 ==========");
        String userInput = "帮我创建一个购物清单文件shopping_list.txt，内容是：\n" +
                "蔬菜：西红柿、黄瓜、土豆\n" +
                "肉类：猪肉、牛肉\n" +
                "调料：酱油、醋、盐";
        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 2. 文件下载工具测试 (DownloadFileTool)
    // ============================================

    @Test
    public void testDownloadFoodImage() {
        System.out.println("========== 测试：下载美食图片 ==========");
        String userInput = "请帮我下载这张美食图片：https://www.baidu.com/img/PCtm_d9c8750bed0b3c7d089fa7d55720d6cf. png " +
                "保存为food_image.png";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testDownloadRecipePDF() {
        System.out.println("========== 测试：下载菜谱PDF ==========");
        String userInput = "请下载这个URL的菜谱文档：https://example.com/recipes/chinese_food.pdf " +
                "保存为chinese_recipes.pdf";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 3. 搜索工具测试 (SearchTool)
    // ============================================

    @Test
    public void testSearchRecipe() {
        System.out.println("========== 测试：搜索菜谱 ==========");
        String userInput = "帮我搜索一下红烧肉的做法";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testSearchFoodNutrition() {
        System.out.println("========== 测试：搜索食物营养信息 ==========");
        String userInput = "搜索一下西兰花的营养价值和功效";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复:  " + response);
        System.out.println("\n");
    }

    @Test
    public void testSearchCuisineHistory() {
        System.out.println("========== 测试：搜索美食历史 ==========");
        String userInput = "搜索川菜的历史和特点";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testSearchRestaurant() {
        System.out.println("========== 测试：搜索餐厅推荐 ==========");
        String userInput = "帮我搜索北京最好的烤鸭店";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 4. 网页抓取工具测试 (WebScrapingTool)
    // ============================================

    @Test
    public void testScrapeRecipeWebsite() {
        System.out.println("========== 测试：抓取菜谱网站 ==========");
        String userInput = "请抓取这个网页的内容：https://www.xiachufang.com/ 获取首页推荐菜谱";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testScrapeFoodBlog() {
        System.out.println("========== 测试：抓取美食博客 ==========");
        String userInput = "抓取这个美食博客的内容：https://example.com/food-blog/pasta-recipe";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 5. Windows终端工具测试 (WinTerminalTool)
    // ============================================

    @Test
    public void testListRecipeFiles() {
        System.out.println("========== 测试：列出菜谱文件 ==========");
        String userInput = "请用命令行列出当前目录下所有的txt文件，我想看看保存了哪些菜谱";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testCheckSystemTime() {
        System.out.println("========== 测试：检查系统时间（用于烹饪计时） ==========");
        String userInput = "帮我查看一下现在的系统时间，我要开始做饭了";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testCreateRecipeFolder() {
        System.out.println("========== 测试：创建菜谱文件夹 ==========");
        String userInput = "请用命令创建一个叫recipes的文件夹，用来存放我的菜谱";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 6. PDF生成工具测试 (PdfGeneratorTool)
    // ============================================

    @Test
    public void testGenerateRecipePDF() {
        System.out.println("========== 测试：生成菜谱PDF ==========");
        String content = """
                # 经典川菜菜谱
                                
                ## 宫保鸡丁
                                
                ### 材料准备
                - 鸡胸肉 300g
                - 花生米 50g
                - 干辣椒 10个
                - 花椒 适量
                - 葱姜蒜 适量
                                
                ### 制作步骤
                1. 鸡胸肉切丁，加料酒、盐、淀粉腌制15分钟
                2. 热锅凉油，炒香花生米盛出
                3. 锅中留底油，爆香干辣椒和花椒
                4. 下鸡丁快速翻炒至变色
                5. 加入调好的酱汁翻炒均匀
                6. 最后加入花生米，翻炒几下即可出锅
                                
                ## 麻婆豆腐
                                
                ### 材料准备
                - 嫩豆腐 500g
                - 牛肉末 100g
                - 豆瓣酱 2勺
                - 花椒粉 适量
                                
                ### 制作步骤
                1. 豆腐切块，焯水备用
                2. 炒香牛肉末
                3. 加豆瓣酱炒出红油
                4. 加入豆腐轻轻翻炒
                5. 调味后撒花椒粉出锅
                                
                # 烹饪小贴士
                - 所有食材要新鲜
                - 火候掌握很重要
                - 调味要适中
                """;

        String userInput = "请帮我生成一个菜谱PDF文件，文件名叫sichuan_recipes.pdf，标题是'川菜大全'，内容如下：\n" + content;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复:  " + response);
        System.out.println("\n");
    }

    @Test
    public void testGenerateNutritionTablePDF() {
        System.out.println("========== 测试：生成营养成分表PDF ==========");
        String userInput = "请生成一个营养成分表PDF，文件名nutrition_table.pdf，" +
                "标题是'常见食物营养成分表'，" +
                "表头是：食物名称,热量(卡),蛋白质(g),脂肪(g)，" +
                "数据行是：米饭,116,2.6,0.3;鸡胸肉,133,24,5;西兰花,34,2.8,0.4";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 7. 综合场景测试（多工具协作）
    // ============================================

    @Test
    public void testCompleteRecipeWorkflow() {
        System.out.println("========== 测试：完整菜谱工作流 ==========");

        // 步骤1：搜索菜谱
        System.out.println("\n--- 步骤1：搜索红烧肉做法 ---");
        String step1 = gourmetApp.doChatWithTools(
                "帮我搜索红烧肉的做法",
                TEST_CHAT_ID);
        System.out.println("AI回复: " + step1);

        // 步骤2：保存到文件
        System.out.println("\n--- 步骤2：保存到文件 ---");
        String step2 = gourmetApp.doChatWithTools(
                "把红烧肉的做法保存到hongshao_pork. txt文件中",
                TEST_CHAT_ID);
        System.out.println("AI回复: " + step2);

        // 步骤3：生成PDF
        System.out.println("\n--- 步骤3：生成PDF菜谱 ---");
        String step3 = gourmetApp.doChatWithTools(
                "请把红烧肉菜谱生成一个精美的PDF文件，文件名叫hongshao_pork.pdf",
                TEST_CHAT_ID);
        System.out.println("AI回复: " + step3);

        System.out.println("\n========== 工作流完成 ==========\n");
    }

    @Test
    public void testWeeklyMenuPlanning() {
        System.out.println("========== 测试：一周菜单规划 ==========");

        String userInput = """
                请帮我规划一周的健康菜单，包括：
                1. 搜索一些健康营养的菜谱
                2. 创建一个weekly_menu.txt文件保存菜单
                3. 生成一个weekly_menu.pdf的精美菜单表
                                
                菜单要求：
                - 周一到周五，每天三餐
                - 营养均衡，荤素搭配
                - 以中式菜肴为主
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testRecipeCollectionAndOrganization() {
        System.out.println("========== 测试：菜谱收集和整理 ==========");

        String userInput = """
                我想建立一个家常菜菜谱库，请帮我：
                1. 搜索10道常见的家常菜做法
                2. 用命令创建一个recipes文件夹
                3. 把每道菜的做法分别保存成txt文件
                4. 最后生成一个总目录PDF文件
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testFoodSafetyInquiry() {
        System.out.println("========== 测试：食品安全查询 ==========");

        String userInput = """
                帮我查询以下问题：
                1. 搜索鸡蛋的保存方法和保质期
                2. 搜索食物中毒的预防措施
                3. 把这些信息整理后保存到food_safety.txt
                4. 生成一个食品安全手册PDF
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testCookingTimerAndReminder() {
        System.out.println("========== 测试：烹饪计时提醒 ==========");

        String userInput = """
                我正在做红烧肉，请帮我：
                1. 查看当前系统时间
                2. 读取hongshao_pork.txt文件中的烹饪步骤
                3. 告诉我每个步骤大概需要多长时间
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testSeasonalMenuRecommendation() {
        System.out.println("========== 测试：时令菜单推荐 ==========");

        String userInput = """
                现在是冬季，请帮我：
                1. 搜索适合冬季吃的时令蔬菜
                2. 搜索冬季养生汤的做法
                3. 创建一个winter_menu.txt文件保存推荐菜谱
                4. 生成一个winter_recipes.pdf精美菜单
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testBakingRecipeWithImages() {
        System.out.println("========== 测试：烘焙菜谱（含图片） ==========");

        String userInput = """
                我想学做蛋糕，请帮我：
                1. 搜索戚风蛋糕的详细做法
                2. 下载一张戚风蛋糕的图片（如果搜索结果中有图片链接）
                3. 把做法保存到chiffon_cake.txt
                4. 生成一个精美的PDF菜谱
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testDietPlanForWeightLoss() {
        System.out.println("========== 测试：减脂饮食计划 ==========");

        String userInput = """
                我想制定一个减脂饮食计划，请帮我：
                1. 搜索低卡路里健康食谱
                2. 搜索减脂期间的饮食注意事项
                3. 创建diet_plan.txt保存计划
                4. 生成一个包含营养成分表的PDF文档
                                
                表格内容：食物,热量,推荐量
                包括：鸡胸肉,133卡/100g,150g;西兰花,34卡/100g,200g;糙米,111卡/100g,100g
                """;

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    // ============================================
    // 8. 对话记忆测试
    // ============================================

    @Test
    public void testConversationMemory() {
        System.out.println("========== 测试：对话记忆功能 ==========");

        String chatId = "memory-test-session";

        // 第一轮对话
        System.out.println("\n--- 第1轮对话 ---");
        String response1 = gourmetApp.doChatWithTools(
                "我想学做意大利面",
                chatId);
        System.out.println("AI:  " + response1);

        // 第二轮对话（基于上下文）
        System.out.println("\n--- 第2轮对话 ---");
        String response2 = gourmetApp.doChatWithTools(
                "帮我搜索一下做法",
                chatId);
        System.out.println("AI: " + response2);

        // 第三轮对话（继续上下文）
        System.out.println("\n--- 第3轮对话 ---");
        String response3 = gourmetApp.doChatWithTools(
                "把这个菜谱保存成文件pasta. txt",
                chatId);
        System.out.println("AI: " + response3);

        // 第四轮对话
        System.out.println("\n--- 第4轮对话 ---");
        String response4 = gourmetApp.doChatWithTools(
                "再生成一个PDF版本",
                chatId);
        System.out.println("AI: " + response4);

        System.out.println("\n========== 对话记忆测试完成 ==========\n");
    }

    // ============================================
    // 9. 错误处理测试
    // ============================================

    @Test
    public void testInvalidFileOperation() {
        System.out.println("========== 测试：无效文件操作 ==========");
        String userInput = "请读取一个不存在的文件nonexistent_recipe.txt";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }

    @Test
    public void testInvalidCommand() {
        System.out.println("========== 测试：无效命令 ==========");
        String userInput = "请执行命令：del /f /q *.*（这是危险命令，应该被拦截）";

        String response = gourmetApp.doChatWithTools(userInput, TEST_CHAT_ID);
        System.out.println("AI回复: " + response);
        System.out.println("\n");
    }
}