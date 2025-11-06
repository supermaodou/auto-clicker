package com.example;

import java.awt.*;

public class Main {
    public static void main(String[] args) {
//        System.out.println("=".repeat(50));
//        System.out.println("Java屏幕自动点击工具");
//        System.out.println("=".repeat(50));

        AutoClicker clicker = new AutoClicker();

        try {
            // 1. 获取屏幕信息
            Dimension screenSize = clicker.getScreenSize();

            // 2. 获取当前鼠标位置
            clicker.getMousePosition();

            // 3. 监控鼠标位置（辅助工具）
//            System.out.println("\n将鼠标移动到目标位置...");
//            clicker.sleep(1000);
//            clicker.monitorMousePosition(1);

            // 4. 示例：点击屏幕中心
//            System.out.println("\n【示例1】1秒后点击屏幕中心...");
//            clicker.sleep(1000);
//            int centerX = screenSize.width / 2;
//            int centerY = screenSize.height / 2;
//            clicker.leftClickAt(centerX, centerY);

            // 5. 示例：平滑移动并点击
//            System.out.println("\n【示例2】平滑移动并点击...");
//            clicker.smoothMoveMouse(centerX + 100, centerY + 100, 20);
//            clicker.leftClick();

            // 6. 示例：双击
            // clicker.doubleClick(100, 100);

            // 7. 示例：右键点击
            // clicker.rightClick(200, 200);

            // 8. 示例：拖拽操作
            // clicker.drag(100, 100, 300, 300);

            // 9. 示例：滚动
            // clicker.scroll(5); // 向下滚动

            // 10. 示例：截图
            // clicker.saveScreenshot("screenshot.png");

            // 11. 示例：获取像素颜色
            // clicker.getPixelColor(100, 100);

            // 12. 示例：连续点击序列
            System.out.println("\n【示例3】执行点击序列...");
            int[][] clickSequence = {
                    {100, 100},
                    {200, 200},
                    {300, 300}
            };

            for (int[] pos : clickSequence) {
                clicker.sleep(4000);
                clicker.leftClickAt(pos[0], pos[1]);
            }

            // 13. 示例：组合键操作（Ctrl+C）
            // clicker.pressKey(KeyEvent.VK_CONTROL);
            // clicker.pressKey(KeyEvent.VK_C);

            // 14. 示例：监控鼠标位置
//            System.out.println("\n【示例4】监控鼠标位置...");
//            clicker.monitorMousePosition(1);

            System.out.println("\n脚本执行完成！");

        } catch (Exception e) {
            System.err.println("执行出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}