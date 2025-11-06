package com.example;

import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.W32APIOptions;

/**
 * 简化版窗口选择器 - 用于调试
 */
public class WindowSelectorTest {

    public interface User32Extended extends User32 {
        User32Extended INSTANCE = Native.load("user32", User32Extended.class, W32APIOptions.DEFAULT_OPTIONS);

        // 正确的WindowFromPoint签名 - 返回HWND
        WinDef.HWND WindowFromPoint(WinDef.POINT.ByValue point);

        // GetAncestor方法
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
            return String.format("窗口: '%s'\n类名: %s\n位置: (%d, %d)\n大小: %d x %d\nHWND: %s",
                    title, className, x, y, width, height, hwnd);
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

    public static WindowInfo getWindowAtMousePosition() {
        try {
            User32Extended user32 = User32Extended.INSTANCE;

            // 创建POINT结构
            WinDef.POINT point = new WinDef.POINT();
            boolean success = user32.GetCursorPos(point);

            System.out.println("GetCursorPos 返回: " + success);
            System.out.println("鼠标位置: (" + point.x + ", " + point.y + ")");

            // 创建ByValue对象传递给WindowFromPoint
            WinDef.POINT.ByValue pointByValue = new WinDef.POINT.ByValue();
            pointByValue.x = point.x;
            pointByValue.y = point.y;

            WinDef.HWND hwnd = user32.WindowFromPoint(pointByValue);

            System.out.println("WindowFromPoint 返回句柄: " + hwnd);

            if (hwnd == null) {
                System.err.println("hwnd 为 null");
                return null;
            }

            WinDef.HWND parentHwnd = user32.GetAncestor(hwnd, GA_ROOT);
            System.out.println("GetAncestor 返回父窗口: " + parentHwnd);

            if (parentHwnd != null) {
                hwnd = parentHwnd;
            }

            WindowInfo info = getWindowInfo(hwnd);
            System.out.println("获取到的窗口信息:");
            System.out.println(info);
            System.out.println("-".repeat(60));

            return info;

        } catch (Exception e) {
            System.err.println("异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        if (!Platform.isWindows()) {
            System.err.println("此程序仅支持Windows系统");
            return;
        }

        System.out.println("=".repeat(60));
        System.out.println("窗口选择器调试测试");
        System.out.println("=".repeat(60));
        System.out.println("5秒后开始测试，请将鼠标移动到目标窗口上...\n");

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n开始获取鼠标位置下的窗口信息:\n");
        WindowInfo info = getWindowAtMousePosition();

        if (info == null) {
            System.err.println("\n[错误] 未能获取窗口信息");
        } else {
            System.out.println("\n[成功] 窗口信息获取完成");
        }

        System.out.println("\n测试完成");
    }
}