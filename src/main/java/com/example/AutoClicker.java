package com.example;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Java屏幕自动点击工具类
 * 使用Java标准库的Robot类，无需额外依赖
 */
public class AutoClicker {

    private Robot robot;
    private int defaultDelay = 500; // 默认延迟（毫秒）

    public AutoClicker() {
        try {
            this.robot = new Robot();
            // 设置自动延迟
            robot.setAutoDelay(defaultDelay);
            // 设置自动等待事件队列
            robot.setAutoWaitForIdle(true);
        } catch (AWTException e) {
            System.err.println("无法创建Robot实例: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取屏幕分辨率
     */
    public Dimension getScreenSize() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        System.out.println("屏幕分辨率: " + screenSize.width + " x " + screenSize.height);
        return screenSize;
    }

    /**
     * 获取当前鼠标位置
     */
    public Point getMousePosition() {
        Point position = MouseInfo.getPointerInfo().getLocation();
        System.out.println("当前鼠标位置: X=" + position.x + ", Y=" + position.y);
        return position;
    }

    /**
     * 移动鼠标到指定位置
     */
    public void moveMouse(int x, int y) {
        System.out.println("移动鼠标到: (" + x + ", " + y + ")");
        robot.mouseMove(x, y);
    }

    /**
     * 平滑移动鼠标到指定位置
     */
    public void smoothMoveMouse(int targetX, int targetY, int steps) {
        Point current = MouseInfo.getPointerInfo().getLocation();
        int startX = current.x;
        int startY = current.y;

        System.out.println("平滑移动鼠标从 (" + startX + ", " + startY + ") 到 (" + targetX + ", " + targetY + ")");

        for (int i = 0; i <= steps; i++) {
            int x = startX + (targetX - startX) * i / steps;
            int y = startY + (targetY - startY) * i / steps;
            robot.mouseMove(x, y);
            robot.delay(10);
        }
    }

    /**
     * 左键单击当前位置
     */
    public void leftClick() {
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        System.out.println("执行左键单击");
    }

    /**
     * 在指定位置左键单击
     */
    public void leftClickAt(int x, int y) {
        moveMouse(x, y);
        leftClick();
    }

    /**
     * 双击
     */
    public void doubleClick(int x, int y) {
        moveMouse(x, y);
        System.out.println("执行双击: (" + x + ", " + y + ")");
        leftClick();
        robot.delay(100);
        leftClick();
    }

    /**
     * 右键单击
     */
    public void rightClick(int x, int y) {
        moveMouse(x, y);
        System.out.println("执行右键点击: (" + x + ", " + y + ")");
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
    }

    /**
     * 中键点击
     */
    public void middleClick(int x, int y) {
        moveMouse(x, y);
        System.out.println("执行中键点击: (" + x + ", " + y + ")");
        robot.mousePress(InputEvent.BUTTON2_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON2_DOWN_MASK);
    }

    /**
     * 鼠标拖拽
     */
    public void drag(int startX, int startY, int endX, int endY) {
        System.out.println("拖拽从 (" + startX + ", " + startY + ") 到 (" + endX + ", " + endY + ")");
        moveMouse(startX, startY);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        smoothMoveMouse(endX, endY, 20);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }

    /**
     * 鼠标滚轮滚动
     * @param wheelAmount 正数向下滚，负数向上滚
     */
    public void scroll(int wheelAmount) {
        System.out.println("滚动鼠标滚轮: " + wheelAmount);
        robot.mouseWheel(wheelAmount);
    }

    /**
     * 截取屏幕
     */
    public BufferedImage captureScreen() {
        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        return robot.createScreenCapture(screenRect);
    }

    /**
     * 截取屏幕区域
     */
    public BufferedImage captureArea(int x, int y, int width, int height) {
        Rectangle area = new Rectangle(x, y, width, height);
        return robot.createScreenCapture(area);
    }

    /**
     * 保存截图
     */
    public void saveScreenshot(String filepath) {
        try {
            BufferedImage screenshot = captureScreen();
            ImageIO.write(screenshot, "png", new File(filepath));
            System.out.println("截图已保存到: " + filepath);
        } catch (Exception e) {
            System.err.println("保存截图失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定位置的像素颜色
     */
    public Color getPixelColor(int x, int y) {
        Color color = robot.getPixelColor(x, y);
        System.out.println("位置 (" + x + ", " + y + ") 的颜色: " + color);
        return color;
    }

    /**
     * 模拟键盘按键
     */
    public void pressKey(int keyCode) {
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }

    /**
     * 设置延迟时间
     */
    public void setDelay(int milliseconds) {
        this.defaultDelay = milliseconds;
        robot.setAutoDelay(milliseconds);
    }

    /**
     * 等待指定时间
     */
    public void sleep(int milliseconds) {
        robot.delay(milliseconds);
    }

    /**
     * 辅助工具：监控鼠标位置
     */
    public void monitorMousePosition(int durationSeconds) {
        System.out.println("开始监控鼠标位置，持续 " + durationSeconds + " 秒...");
        long endTime = System.currentTimeMillis() + durationSeconds * 1000L;

        while (System.currentTimeMillis() < endTime) {
            Point pos = MouseInfo.getPointerInfo().getLocation();
            System.out.print("\r位置: X=" + pos.x + ", Y=" + pos.y + "    ");
            robot.delay(100);
        }
        System.out.println("\n监控完成");
    }

}