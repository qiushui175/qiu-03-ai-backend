package com.qiushui.qiu03aiagentbackend;

/**
 * @author qiu
 * @version 1.0
 * @className MainTest
 * @packageName com.qiushui.qiu03aiagentbackend
 * @Description
 * @date 2025/11/13 20:49
 * @since 1.0
 */
// Main.java - 一个文件就够了
public class MainTest {

    // 1. “订单”类 (The Order)
    // 这个类负责收集你所有的点餐要求。
    static class Order {
        private String dishName; // 你点的菜
        private Class<?> plateType; // 你指定的“盘子”类型

        public Order() {
            System.out.println("  📝 服务员拿来一张空订单。");
        }

        // 像 .user()，告诉服务员你要点什么菜
        public Order withDish(String dish) {
            System.out.println("  ✍️ 在订单上写下菜名: " + dish);
            this.dishName = dish;
            return this; // 返回订单自身，让你继续提要求
        }

        // 像 .entity()，告诉服务员用什么盘子装
        public Order usePlate(Class<?> plate) {
            System.out.println("  🎨 在订单上画下盘子样式: " + plate.getSimpleName());
            this.plateType = plate;
            return this; // 返回订单自身，让你继续提要求
        }

        // 像 .call()，你喊“下单！”
        public PreparedDish cook() {
            System.out.println("\n  🗣️ 你喊道：“服务员，下单！”");
            System.out.println("  🏃 服务员拿着写满要求的完整订单跑向厨房...");

            // --- 厨房开始做菜（模拟AI工作）---
            // 厨房看到订单上画了“盘子”的样式，所以它知道要做成什么样。
            String cookedFood;
            if (this.plateType == FancyPlate.class) {
                System.out.println("  🍳 厨房看到要用'花式盘子'，所以做得特别精致。");
                cookedFood = "一份精致的【" + this.dishName + "】";
            } else {
                cookedFood = "一份普通的【" + this.dishName + "】";
            }
            System.out.println("  ✅ 厨房做好了菜: " + cookedFood);

            // 菜做好了，但还只是一个“半成品”，需要服务员端过来。
            // 返回一个“准备好的菜”对象。
            return new PreparedDish(cookedFood);
        }
    }

    // 2. “准备好的菜”类 (The Prepared Dish)
    // 这就像 .call() 返回的那个中间结果。
    static class PreparedDish {
        private final String food;

        public PreparedDish(String food) {
            this.food = food;
        }

        // 这就是 .entity() 的后半部分工作：把菜放到你面前的盘子里。
        public <T> T placeOn(Class<T> plateClass) {
            System.out.println("  🍽️ 服务员把做好的菜，装到你指定的 " + plateClass.getSimpleName() + " 中...");

            // 模拟把字符串变成一个真正的Java对象
            if (plateClass == FancyPlate.class) {
                return (T) new FancyPlate(this.food);
            }
            return null;
        }
    }

    // 3. 目标“盘子”类 (The Target Plate)
    static class FancyPlate {
        private final String content;
        public FancyPlate(String content) { this.content = content; }
        @Override
        public String toString() { return "一个装着「" + content + "」的漂亮花式盘子"; }
    }


    // --- 让我们开始点餐！ ---
    public static void main(String[] args) {
        System.out.println("--- 开始点餐流程 ---");

        Order myOrder = new Order(); // 相当于 client.prompt()

        // 链式调用
        PreparedDish preparedDish = myOrder
                .withDish("宫保鸡丁")          // 在订单上写下菜名
                .usePlate(FancyPlate.class)   // 在订单上画下盘子样式
                .cook();                      // 喊“下单！”，厨房开工

        // 上一步 .cook() 返回了一个“准备好的菜”
        // 现在服务员把它端到你面前的盘子里
        FancyPlate finalDish = preparedDish.placeOn(FancyPlate.class);

        System.out.println("\n--- 点餐结束 ---");
        System.out.println("你最终得到的菜品: " + finalDish);
    }
}