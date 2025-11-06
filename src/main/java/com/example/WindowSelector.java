package com.example;

import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.W32APIOptions;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * 窗口选择器 - 获取鼠标下的窗口坐标
 * Maven依赖:
 * <dependency>
 *     <groupId>net.java.dev.jna</groupId>
 *     <artifactId>jna</artifactId>
 *     <version>5.13.0</version>
 * </dependency>
 * <dependency>
 *     <groupId>net.java.dev.jna</groupId>
 *     <artifactId>jna-platform</artifactId>
 *     <version>5.13.0</version>
 * </dependency>
 */
public class WindowSelector {

    /**
     * 扩展User32接口，添加缺失的方法
     */
    public interface User32Extended extends User32 {
        User32Extended INSTANCE = Native.load("user32", User32Extended.class, W32APIOptions.DEFAULT_OPTIONS);

        // 添加WindowFromPoint方法 - 使用ByValue传递POINT参数
        WinDef.HWND WindowFromPoint(WinDef.POINT.ByValue point);

        // 添加GetAncestor方法
        WinDef.HWND GetAncestor(WinDef.HWND hwnd, int gaFlags);
    }

    // GetAncestor的标志常量
    public static final int GA_PARENT = 1;
    public static final int GA_ROOT = 2;
    public static final int GA_ROOTOWNER = 3;

    /**
     * 窗口信息类
     */
    public static class WindowInfo {
        public String title;
        public String className;
        public int x, y, width, height;
        public WinDef.HWND hwnd;

        @Override
        public String toString() {
            return String.format("窗口: '%s'\n类名: %s\n位置: (%d, %d)\n大小: %d x %d\nHWND: %s",
                    title, className, x, y, width, height, hwnd);
        }
    }

    /**
     * 获取鼠标位置下的窗口信息
     */
    public static WindowInfo getWindowAtMousePosition() {
        if (!Platform.isWindows()) {
            System.err.println("此功能仅支持Windows系统");
            return null;
        }

        try {
            User32Extended user32 = User32Extended.INSTANCE;

            // 获取鼠标位置
            WinDef.POINT point = new WinDef.POINT();
            boolean success = user32.GetCursorPos(point);

            if (!success) {
                System.err.println("获取鼠标位置失败");
                return null;
            }

            // 创建ByValue对象传递给WindowFromPoint
            WinDef.POINT.ByValue pointByValue = new WinDef.POINT.ByValue();
            pointByValue.x = point.x;
            pointByValue.y = point.y;

            WinDef.HWND hwnd = user32.WindowFromPoint(pointByValue);

            if (hwnd == null) {
                System.err.println("未找到窗口，鼠标位置: (" + point.x + ", " + point.y + ")");
                return null;
            }

            // 获取顶层父窗口
            WinDef.HWND parentHwnd = user32.GetAncestor(hwnd, GA_ROOT);
            if (parentHwnd != null && !parentHwnd.equals(hwnd)) {
                hwnd = parentHwnd;
            }

            WindowInfo info = getWindowInfo(hwnd);
            return info;

        } catch (Exception e) {
            System.err.println("获取窗口信息异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取窗口详细信息
     */
    public static WindowInfo getWindowInfo(WinDef.HWND hwnd) {
        User32Extended user32 = User32Extended.INSTANCE;
        WindowInfo info = new WindowInfo();
        info.hwnd = hwnd;

        // 获取窗口标题
        char[] titleBuffer = new char[1024];
        user32.GetWindowText(hwnd, titleBuffer, titleBuffer.length);
        info.title = Native.toString(titleBuffer);

        // 获取窗口类名
        char[] classBuffer = new char[256];
        user32.GetClassName(hwnd, classBuffer, classBuffer.length);
        info.className = Native.toString(classBuffer);

        // 获取窗口位置和大小
        WinDef.RECT rect = new WinDef.RECT();
        user32.GetWindowRect(hwnd, rect);
        info.x = rect.left;
        info.y = rect.top;
        info.width = rect.right - rect.left;
        info.height = rect.bottom - rect.top;

        return info;
    }

    /**
     * 启动交互式窗口选择器（使用按钮版本）
     */
    public static void startInteractiveSelector() {
        System.out.println("=".repeat(60));
        System.out.println("交互式窗口选择器");
        System.out.println("=".repeat(60));

        // 创建控制面板
        JFrame controlFrame = new JFrame("窗口选择器");
        controlFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        controlFrame.setSize(500, 300);
        controlFrame.setAlwaysOnTop(true);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 信息显示区域
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoArea.setText("将鼠标移动到目标窗口上，然后点击【选中当前窗口】按钮\n");
        JScrollPane scrollPane = new JScrollPane(infoArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton selectButton = new JButton("选中当前窗口");
        selectButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        selectButton.setPreferredSize(new Dimension(150, 40));

        JButton listButton = new JButton("列出所有窗口");
        listButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));

        JButton exitButton = new JButton("退出");
        exitButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));

        buttonPanel.add(selectButton);
        buttonPanel.add(listButton);
        buttonPanel.add(exitButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        controlFrame.add(mainPanel);
        controlFrame.setLocationRelativeTo(null);
        controlFrame.setVisible(true);

        // 创建高亮窗口
        JWindow highlightWindow = new JWindow();
        highlightWindow.setAlwaysOnTop(true);
        JPanel highlightPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                // 绘制半透明填充
                g2d.setColor(new Color(0, 120, 215, 60));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                // 绘制边框
                g2d.setColor(new Color(0, 120, 215, 255));
                g2d.setStroke(new BasicStroke(4));
                g2d.drawRect(2, 2, getWidth() - 4, getHeight() - 4);
            }
        };
        highlightPanel.setOpaque(false);
        highlightWindow.add(highlightPanel);

        // 定时器：更新高亮
        final WindowInfo[] currentWindow = {null};
        Timer updateTimer = new Timer(100, e -> {
            try {
                WindowInfo info = getWindowAtMousePosition();
                if (info != null && info.width > 0 && info.height > 0) {
                    currentWindow[0] = info;

                    // 跳过自己的窗口
                    if (info.title.equals("窗口选择器") || info.className.contains("SunAwtFrame")) {
                        highlightWindow.setVisible(false);
                        return;
                    }

                    // 更新高亮窗口位置
                    highlightWindow.setBounds(info.x, info.y, info.width, info.height);
                    if (!highlightWindow.isVisible()) {
                        highlightWindow.setVisible(true);
                    }
                    highlightPanel.repaint();

                    // 更新信息显示（简短版）
                    String shortInfo = String.format("当前窗口: %s\n位置: (%d, %d)  大小: %dx%d",
                            info.title.isEmpty() ? "[无标题]" : info.title,
                            info.x, info.y, info.width, info.height);

                    if (!infoArea.getText().startsWith("当前窗口: " + (info.title.isEmpty() ? "[无标题]" : info.title))) {
                        String currentText = infoArea.getText();
                        if (currentText.contains("✓ 已选中窗口:")) {
                            // 保留选中信息，只更新当前窗口
                            String[] parts = currentText.split("\\n\\n", 2);
                            if (parts.length > 1) {
                                infoArea.setText(parts[0] + "\n\n" + shortInfo + "\n\n将鼠标移到目标窗口上，点击【选中当前窗口】按钮");
                            } else {
                                infoArea.setText(shortInfo + "\n\n将鼠标移到目标窗口上，点击【选中当前窗口】按钮");
                            }
                        } else {
                            infoArea.setText(shortInfo + "\n\n将鼠标移到目标窗口上，点击【选中当前窗口】按钮");
                        }
                    }
                } else {
                    // 没有找到窗口，隐藏高亮
                    highlightWindow.setVisible(false);
                }
            } catch (Exception ex) {
                System.err.println("更新定时器异常: " + ex.getMessage());
            }
        });
        updateTimer.start();

        // 选中按钮事件
        selectButton.addActionListener(e -> {
            if (currentWindow[0] != null) {
                WindowInfo info = currentWindow[0];
                System.out.println("\n✓ 已选中窗口:");
                System.out.println(info);
                System.out.println("-".repeat(60));

                infoArea.setText(String.format(
                        "✓ 已选中窗口:\n\n" +
                                "窗口标题: %s\n" +
                                "窗口类名: %s\n" +
                                "位置: (%d, %d)\n" +
                                "大小: %d x %d\n" +
                                "窗口句柄: %s\n\n" +
                                "继续移动鼠标选择其他窗口，或点击【退出】",
                        info.title, info.className, info.x, info.y,
                        info.width, info.height, info.hwnd
                ));
            }
        });

        // 列出所有窗口按钮
        listButton.addActionListener(e -> {
            infoArea.setText("正在获取所有窗口列表...\n");
            SwingUtilities.invokeLater(() -> {
                StringBuilder sb = new StringBuilder("所有可见窗口:\n\n");
                User32Extended user32 = User32Extended.INSTANCE;
                final int[] count = {0};

                user32.EnumWindows((hwnd, data) -> {
                    if (user32.IsWindowVisible(hwnd)) {
                        WindowInfo info = getWindowInfo(hwnd);
                        if (info.title != null && !info.title.trim().isEmpty()) {
                            count[0]++;
                            sb.append(String.format("%d. %s\n   位置: (%d, %d), 大小: %dx%d\n\n",
                                    count[0], info.title, info.x, info.y, info.width, info.height));
                        }
                    }
                    return true;
                }, null);

                infoArea.setText(sb.toString());
                infoArea.setCaretPosition(0);
            });
        });

        // 退出按钮
        exitButton.addActionListener(e -> {
            updateTimer.stop();
            highlightWindow.dispose();
            controlFrame.dispose();
            System.out.println("\n退出窗口选择器");
            System.exit(0);
        });

        // 窗口关闭事件
        controlFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                updateTimer.stop();
                highlightWindow.dispose();
            }
        });
    }

    /**
     * 获取所有可见窗口列表
     */
    public static void listAllWindows() {
        if (!Platform.isWindows()) {
            System.err.println("此功能仅支持Windows系统");
            return;
        }

        User32Extended user32 = User32Extended.INSTANCE;
        System.out.println("\n所有可见窗口:");
        System.out.println("=".repeat(60));

        user32.EnumWindows(new WinUser.WNDENUMPROC() {
            int count = 0;

            @Override
            public boolean callback(WinDef.HWND hwnd, com.sun.jna.Pointer data) {
                if (user32.IsWindowVisible(hwnd)) {
                    WindowInfo info = getWindowInfo(hwnd);
                    if (info.title != null && !info.title.isEmpty()) {
                        count++;
                        System.out.println(count + ". " + info.title);
                        System.out.println("   位置: (" + info.x + ", " + info.y +
                                "), 大小: " + info.width + "x" + info.height);
                    }
                }
                return true;
            }
        }, null);

        System.out.println("=".repeat(60));
    }

    /**
     * 根据标题查找窗口
     */
    public static WindowInfo findWindowByTitle(String title) {
        if (!Platform.isWindows()) {
            System.err.println("此功能仅支持Windows系统");
            return null;
        }

        User32Extended user32 = User32Extended.INSTANCE;
        WinDef.HWND hwnd = user32.FindWindow(null, title);

        if (hwnd == null) {
            System.out.println("未找到标题为 '" + title + "' 的窗口");
            return null;
        }

        return getWindowInfo(hwnd);
    }

    /**
     * 激活窗口（置顶显示）
     */
    public static void activateWindow(WinDef.HWND hwnd) {
        if (!Platform.isWindows()) {
            System.err.println("此功能仅支持Windows系统");
            return;
        }

        User32Extended user32 = User32Extended.INSTANCE;
        user32.ShowWindow(hwnd, User32.SW_RESTORE);
        user32.SetForegroundWindow(hwnd);
        System.out.println("窗口已激活");
    }

    /**
     * 简单测试 - 直接获取当前鼠标下的窗口
     */
    public static void simpleTest() {
        System.out.println("3秒后将获取鼠标位置下的窗口信息...");
        System.out.println("请将鼠标移动到目标窗口上");

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WindowInfo info = getWindowAtMousePosition();
        if (info != null) {
            System.out.println("\n检测到的窗口信息:");
            System.out.println(info);
        } else {
            System.out.println("未检测到窗口");
        }
    }

    // ========== 使用示例 ==========

    public static void main(String[] args) {
        if (!Platform.isWindows()) {
            System.err.println("此程序仅支持Windows系统");
            return;
        }

        // 示例1: 启动交互式窗口选择器（使用按钮，最稳定）
        startInteractiveSelector();

        // 示例2: 简单测试（3秒后获取鼠标下的窗口）
        // simpleTest();

        // 示例3: 列出所有窗口
        // listAllWindows();

        // 示例4: 查找特定窗口
        // WindowInfo info = findWindowByTitle("记事本");
        // if (info != null) {
        //     System.out.println(info);
        //     activateWindow(info.hwnd);
        // }
    }
}