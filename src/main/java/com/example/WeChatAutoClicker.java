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
import java.awt.image.BufferedImage;

/**
 * 微信窗口自动点击工具
 * 整合WindowSelector和AutoClicker功能
 */
public class WeChatAutoClicker {
    
    // ========== WindowSelector部分 ==========
    
    public interface User32Extended extends User32 {
        User32Extended INSTANCE = Native.load("user32", User32Extended.class, W32APIOptions.DEFAULT_OPTIONS);
        WinDef.HWND WindowFromPoint(WinDef.POINT.ByValue point);
        WinDef.HWND GetAncestor(WinDef.HWND hwnd, int gaFlags);
    }
    
    public static final int GA_ROOT = 2;
    
    public static class WindowInfo {
        public String title;
        public String className;
        public int x, y, width, height;
        public WinDef.HWND hwnd;
        
        @Override
        public String toString() {
            return String.format("窗口: '%s'\n类名: %s\n位置: (%d, %d)\n大小: %d x %d",
                    title, className, x, y, width, height);
        }
    }
    
    public static WindowInfo getWindowInfo(WinDef.HWND hwnd) {
        User32Extended user32 = User32Extended.INSTANCE;
        WindowInfo info = new WindowInfo();
        info.hwnd = hwnd;
        
        char[] titleBuffer = new char[1024];
        user32.GetWindowText(hwnd, titleBuffer, titleBuffer.length);
        info.title = Native.toString(titleBuffer);
        
        char[] classBuffer = new char[256];
        user32.GetClassName(hwnd, classBuffer, classBuffer.length);
        info.className = Native.toString(classBuffer);
        
        WinDef.RECT rect = new WinDef.RECT();
        user32.GetWindowRect(hwnd, rect);
        info.x = rect.left;
        info.y = rect.top;
        info.width = rect.right - rect.left;
        info.height = rect.bottom - rect.top;
        
        return info;
    }
    
    public static WindowInfo findWindowByTitle(String title) {
        User32Extended user32 = User32Extended.INSTANCE;
        WinDef.HWND hwnd = user32.FindWindow(null, title);
        
        if (hwnd == null) {
            System.out.println("未找到标题为 '" + title + "' 的窗口");
            return null;
        }
        
        return getWindowInfo(hwnd);
    }
    
    public static void activateWindow(WinDef.HWND hwnd) {
        User32Extended user32 = User32Extended.INSTANCE;
        user32.ShowWindow(hwnd, User32.SW_RESTORE);
        user32.SetForegroundWindow(hwnd);
    }
    
    public static WindowInfo getWindowAtMousePosition() {
        try {
            User32Extended user32 = User32Extended.INSTANCE;
            
            WinDef.POINT point = new WinDef.POINT();
            user32.GetCursorPos(point);
            
            WinDef.POINT.ByValue pointByValue = new WinDef.POINT.ByValue();
            pointByValue.x = point.x;
            pointByValue.y = point.y;
            
            WinDef.HWND hwnd = user32.WindowFromPoint(pointByValue);
            if (hwnd == null) return null;
            
            WinDef.HWND parentHwnd = user32.GetAncestor(hwnd, GA_ROOT);
            if (parentHwnd != null && !parentHwnd.equals(hwnd)) {
                hwnd = parentHwnd;
            }
            
            return getWindowInfo(hwnd);
        } catch (Exception e) {
            return null;
        }
    }
    
    // ========== AutoClicker部分 ==========
    
    private Robot robot;
    
    public WeChatAutoClicker() {
        try {
            this.robot = new Robot();
            robot.setAutoDelay(100);
            robot.setAutoWaitForIdle(true);
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
    
    public void moveMouse(int x, int y) {
        robot.mouseMove(x, y);
    }
    
    public void leftClick() {
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }

    public void rightClick() {
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
    }
    
    public void leftClickAt(int x, int y) {
        moveMouse(x, y);
        robot.delay(200);
        leftClick();
    }

    public void paipai(int x, int y) {
        moveMouse(x, y);
        robot.delay(200);
        rightClick();
        moveMouse(50, 200);
        leftClick();
    }
    
    public void sleep(int milliseconds) {
        robot.delay(milliseconds);
    }
    
    // ========== 整合功能：交互式窗口内元素选择器 ==========
    
    public static void startElementSelector() {
        if (!Platform.isWindows()) {
            System.err.println("此程序仅支持Windows系统");
            return;
        }
        
        WeChatAutoClicker clicker = new WeChatAutoClicker();
        
        JFrame frame = new JFrame("微信窗口自动点击工具");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setAlwaysOnTop(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // 信息显示区
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        infoArea.setText("步骤1: 点击【查找微信窗口】按钮\n");
        JScrollPane scrollPane = new JScrollPane(infoArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        JButton findWeChatBtn = new JButton("查找微信窗口");
        JButton selectElementBtn = new JButton("选择要点击的元素");
        JButton clickBtn = new JButton("执行点击");
        JButton captureBtn = new JButton("截图保存窗口");
        JButton testBtn = new JButton("测试点击序列");
        JButton exitBtn = new JButton("退出");
        
        findWeChatBtn.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        selectElementBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        clickBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        captureBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        testBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        exitBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        
        buttonPanel.add(findWeChatBtn);
        buttonPanel.add(selectElementBtn);
        buttonPanel.add(clickBtn);
        buttonPanel.add(captureBtn);
        buttonPanel.add(testBtn);
        buttonPanel.add(exitBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        // 存储选中的窗口和点击位置
        final WindowInfo[] selectedWindow = {null};
        final Point[] clickPosition = {null};
        
        // 高亮窗口
        JWindow highlightWindow = new JWindow();
        highlightWindow.setAlwaysOnTop(true);
        JPanel highlightPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(0, 120, 215, 60));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.setColor(new Color(0, 120, 215, 255));
                g2d.setStroke(new BasicStroke(4));
                g2d.drawRect(2, 2, getWidth() - 4, getHeight() - 4);
            }
        };
        highlightPanel.setOpaque(false);
        highlightWindow.add(highlightPanel);
        
        // 点击位置标记窗口
        JWindow markerWindow = new JWindow();
        markerWindow.setAlwaysOnTop(true);
        markerWindow.setSize(20, 20);
        JPanel markerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.RED);
                g2d.fillOval(2, 2, 16, 16);
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(2, 2, 16, 16);
            }
        };
        markerPanel.setOpaque(false);
        markerWindow.add(markerPanel);
        
        // 1. 查找微信窗口
        findWeChatBtn.addActionListener(e -> {
            WindowInfo info = findWindowByTitle("微信");
            if (info != null) {
                selectedWindow[0] = info;
                activateWindow(info.hwnd);
                
                // 显示高亮
                highlightWindow.setBounds(info.x, info.y, info.width, info.height);
                highlightWindow.setVisible(true);
                highlightPanel.repaint();
                
                infoArea.setText(String.format(
                    "✓ 已找到微信窗口:\n\n%s\n\n步骤2: 点击【选择要点击的元素】按钮\n" +
                    "然后将鼠标移动到微信窗口内要点击的位置\n" +
                    "3秒后会自动记录鼠标位置",
                    info.toString()
                ));
                
                System.out.println("已找到微信窗口: " + info);
            } else {
                infoArea.setText("❌ 未找到微信窗口\n\n请确保微信已打开，然后重试");
            }
        });
        
        // 2. 选择要点击的元素
        selectElementBtn.addActionListener(e -> {
            if (selectedWindow[0] == null) {
                infoArea.setText("❌ 请先点击【查找微信窗口】按钮");
                return;
            }
            
            infoArea.setText("准备选择点击位置...\n\n" +
                "请将鼠标移动到微信窗口内要点击的位置\n" +
                "3秒后会自动记录当前鼠标位置");
            
            // 3秒倒计时
            Timer countdownTimer = new Timer(1000, null);
            final int[] countdown = {3};
            countdownTimer.addActionListener(evt -> {
                if (countdown[0] > 0) {
                    infoArea.setText(String.format(
                        "准备选择点击位置...\n\n" +
                        "请将鼠标移动到微信窗口内要点击的位置\n" +
                        "%d 秒后记录位置...", countdown[0]
                    ));
                    countdown[0]--;
                } else {
                    countdownTimer.stop();
                    
                    // 获取鼠标位置
                    Point mousePos = MouseInfo.getPointerInfo().getLocation();
                    clickPosition[0] = mousePos;
                    
                    WindowInfo window = selectedWindow[0];
                    int relativeX = mousePos.x - window.x;
                    int relativeY = mousePos.y - window.y;
                    
                    // 显示标记
                    markerWindow.setLocation(mousePos.x - 10, mousePos.y - 10);
                    markerWindow.setVisible(true);
                    
                    infoArea.setText(String.format(
                        "✓ 已记录点击位置:\n\n" +
                        "屏幕坐标: (%d, %d)\n" +
                        "窗口内相对坐标: (%d, %d)\n\n" +
                        "步骤3: 点击【执行点击】按钮进行点击",
                        mousePos.x, mousePos.y, relativeX, relativeY
                    ));
                    
                    System.out.println(String.format(
                        "点击位置 - 屏幕: (%d, %d), 相对: (%d, %d)",
                        mousePos.x, mousePos.y, relativeX, relativeY
                    ));
                }
            });
            countdownTimer.start();
        });
        
        // 3. 执行点击
        clickBtn.addActionListener(e -> {
            if (selectedWindow[0] == null) {
                infoArea.setText("❌ 请先点击【查找微信窗口】按钮");
                return;
            }
            if (clickPosition[0] == null) {
                infoArea.setText("❌ 请先点击【选择要点击的元素】按钮");
                return;
            }
            
            // 先激活窗口
            activateWindow(selectedWindow[0].hwnd);
            clicker.sleep(500);
            
            // 执行点击
            int x = clickPosition[0].x;
            int y = clickPosition[0].y;
            
            infoArea.append("\n\n执行点击: (" + x + ", " + y + ")");
            System.out.println("执行点击: (" + x + ", " + y + ")");
            
            clicker.leftClickAt(x, y);
            
            infoArea.append("\n✓ 点击完成");
        });
        
        // 4. 截图保存窗口
        captureBtn.addActionListener(e -> {
            if (selectedWindow[0] == null) {
                infoArea.setText("❌ 请先点击【查找微信窗口】按钮");
                return;
            }
            
            try {
                WindowInfo window = selectedWindow[0];
                Rectangle rect = new Rectangle(window.x, window.y, window.width, window.height);
                BufferedImage screenshot = clicker.robot.createScreenCapture(rect);
                
                String filename = "wechat_screenshot_" + System.currentTimeMillis() + ".png";
                javax.imageio.ImageIO.write(screenshot, "png", new java.io.File(filename));
                
                infoArea.append("\n\n✓ 截图已保存: " + filename);
                System.out.println("截图已保存: " + filename);
            } catch (Exception ex) {
                infoArea.append("\n\n❌ 截图失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // 5. 测试点击序列
        testBtn.addActionListener(e -> {
            if (selectedWindow[0] == null) {
                infoArea.setText("❌ 请先点击【查找微信窗口】按钮");
                return;
            }
            
            infoArea.append("\n\n开始测试点击序列...");
            
            // 在新线程中执行，避免阻塞UI
            new Thread(() -> {
                WindowInfo window = selectedWindow[0];
                
                // 示例：在窗口中心和四个角点击
                int[][] positions = {
                    {window.x + window.width / 2, window.y + window.height / 2}, // 中心
                    {window.x + 50, window.y + 50},                              // 左上
                    {window.x + window.width - 50, window.y + 50},              // 右上
                    {window.x + 50, window.y + window.height - 50},            // 左下
                    {window.x + window.width - 50, window.y + window.height - 50} // 右下
                };
                
                for (int i = 0; i < positions.length; i++) {
                    int x = positions[i][0];
                    int y = positions[i][1];
                    
                    SwingUtilities.invokeLater(() -> 
                        infoArea.append("\n点击位置: (" + x + ", " + y + ")")
                    );
                    
                    clicker.leftClickAt(x, y);
                    clicker.sleep(1000);
                }
                
                SwingUtilities.invokeLater(() -> 
                    infoArea.append("\n\n✓ 测试序列完成")
                );
            }).start();
        });
        
        // 6. 退出
        exitBtn.addActionListener(e -> {
            highlightWindow.dispose();
            markerWindow.dispose();
            frame.dispose();
            System.exit(0);
        });
        
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                highlightWindow.dispose();
                markerWindow.dispose();
            }
        });
    }
    
    // ========== 使用示例 ==========
    
    public static void main(String[] args) {
        if (!Platform.isWindows()) {
            System.err.println("此程序仅支持Windows系统");
            return;
        }
        
        // 方式1: 使用可视化界面（推荐）
        startElementSelector();
        
        // 方式2: 直接编程方式
        // programmaticExample();
    }
    
    /**
     * 编程方式示例
     */
    public static void programmaticExample() {
        WeChatAutoClicker clicker = new WeChatAutoClicker();
        
        // 1. 查找微信窗口
        WindowInfo wechatWindow = findWindowByTitle("微信");
        if (wechatWindow == null) {
            System.err.println("未找到微信窗口");
            return;
        }
        
        System.out.println("找到微信窗口: " + wechatWindow);
        
        // 2. 激活窗口
        activateWindow(wechatWindow.hwnd);
        clicker.sleep(1000);
        
        // 3. 点击窗口内的相对位置
        // 例如：点击窗口左上角偏移(100, 100)的位置
        int clickX = wechatWindow.x + 100;
        int clickY = wechatWindow.y + 100;
        
        System.out.println("点击位置: (" + clickX + ", " + clickY + ")");
        clicker.leftClickAt(clickX, clickY);
        
        // 4. 执行一系列点击
        clicker.sleep(1000);
        clicker.leftClickAt(wechatWindow.x + 200, wechatWindow.y + 150);
        
        System.out.println("点击完成");
    }
}