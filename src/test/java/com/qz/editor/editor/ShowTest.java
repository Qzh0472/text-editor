package com.qz.editor.editor;

/**
 * Show 功能专项测试
 * 测试文本显示操作的各种情况
 */
public class ShowTest {
    private static int passed = 0;
    private static int total = 0;
    
    public static void main(String[] args) {
        System.out.println("=== Show 功能专项测试 ===\n");
        
        try {
            // 基础显示功能测试
            testBasicShow();
            
            // 范围显示测试
            testRangeShow();
            
            // 边界情况测试
            testEdgeCases();
            
            // 异常情况测试
            testExceptionCases();
            
            // 返回值验证测试
            testReturnValue();
            
            // 结果显示
            printResults();
            
        } catch (Exception e) {
            System.out.println("💥 测试过程发生严重异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 测试基础显示功能
     */
    private static void testBasicShow() {
        printTestHeader("基础显示功能测试");
        
        // 测试1: 空文件显示
        try {
            TextEditor editor = new TextEditor();
            String content = editor.show();
            checkTest("空文件显示", 
                     content.isEmpty(), 
                     "空文件应该返回空字符串");
        } catch (Exception e) {
            checkTest("空文件显示", false, "异常: " + e.getMessage());
        }
        
        // 测试2: 单行文件显示
        try {
            TextEditor editor = new TextEditor();
            editor.append("Hello World");
            String content = editor.show();
            checkTest("单行文件显示", 
                     content.contains("Hello World") && 
                     content.contains("1:"), 
                     "单行显示格式错误");
        } catch (Exception e) {
            checkTest("单行文件显示", false, "异常: " + e.getMessage());
        }
        
        // 测试3: 多行文件完整显示
        try {
            TextEditor editor = new TextEditor();
            editor.append("第一行");
            editor.append("第二行");
            editor.append("第三行");
            String content = editor.show();
            
            checkTest("多行文件完整显示", 
                     content.contains("1: 第一行") && 
                     content.contains("2: 第二行") && 
                     content.contains("3: 第三行"), 
                     "多行显示内容不完整");
        } catch (Exception e) {
            checkTest("多行文件完整显示", false, "异常: " + e.getMessage());
        }
        
        // 测试4: 显示顺序验证
        try {
            TextEditor editor = new TextEditor();
            editor.append("A");
            editor.append("B");
            editor.append("C");
            String content = editor.show();
            String[] lines = content.split("\n");
            
            checkTest("显示顺序验证", 
                     lines.length == 3 && 
                     lines[0].contains("A") && 
                     lines[1].contains("B") && 
                     lines[2].contains("C"), 
                     "显示顺序错误");
        } catch (Exception e) {
            checkTest("显示顺序验证", false, "异常: " + e.getMessage());
        }
    }
    
    /**
     * 测试范围显示功能
     */
    private static void testRangeShow() {
        printTestHeader("范围显示测试");
        
        // 测试5: 显示指定行范围（中间部分）
        try {
            TextEditor editor = new TextEditor();
            editor.append("第1行");
            editor.append("第2行");
            editor.append("第3行");
            editor.append("第4行");
            editor.append("第5行");
            
            String content = editor.show(2, 4);
            checkTest("显示中间范围", 
                     content.contains("2: 第2行") && 
                     content.contains("3: 第3行") && 
                     content.contains("4: 第4行") && 
                     !content.contains("第1行") && 
                     !content.contains("第5行"), 
                     "范围显示内容错误");
        } catch (Exception e) {
            checkTest("显示中间范围", false, "异常: " + e.getMessage());
        }
        
        // 测试6: 显示开头范围
        try {
            TextEditor editor = new TextEditor();
            editor.append("A");
            editor.append("B");
            editor.append("C");
            editor.append("D");
            
            String content = editor.show(1, 2);
            checkTest("显示开头范围", 
                     content.contains("1: A") && 
                     content.contains("2: B") && 
                     !content.contains("C") && 
                     !content.contains("D"), 
                     "开头范围显示错误");
        } catch (Exception e) {
            checkTest("显示开头范围", false, "异常: " + e.getMessage());
        }
        
        // 测试7: 显示结尾范围
        try {
            TextEditor editor = new TextEditor();
            editor.append("A");
            editor.append("B");
            editor.append("C");
            editor.append("D");
            
            String content = editor.show(3, 4);
            checkTest("显示结尾范围", 
                     content.contains("3: C") && 
                     content.contains("4: D") && 
                     !content.contains("A") && 
                     !content.contains("B"), 
                     "结尾范围显示错误");
        } catch (Exception e) {
            checkTest("显示结尾范围", false, "异常: " + e.getMessage());
        }
        
        // 测试8: 显示单行范围
        try {
            TextEditor editor = new TextEditor();
            editor.append("第一行");
            editor.append("第二行");
            editor.append("第三行");
            
            String content = editor.show(2, 2);
            checkTest("显示单行范围", 
                     content.equals("2: 第二行"), 
                     "单行范围显示错误");
        } catch (Exception e) {
            checkTest("显示单行范围", false, "异常: " + e.getMessage());
        }
        
        // 测试9: 范围显示格式验证
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试行1");
            editor.append("测试行2");
            editor.append("测试行3");
            
            String content = editor.show(1, 3);
            String[] lines = content.split("\n");
            
            checkTest("范围显示格式验证", 
                     lines.length == 3 && 
                     lines[0].startsWith("1:") && 
                     lines[1].startsWith("2:") && 
                     lines[2].startsWith("3:"), 
                     "范围显示格式错误");
        } catch (Exception e) {
            checkTest("范围显示格式验证", false, "异常: " + e.getMessage());
        }
    }
    
    /**
     * 测试边界情况
     */
    private static void testEdgeCases() {
        printTestHeader("边界情况测试");
        
        // 测试10: 空行显示
        try {
            TextEditor editor = new TextEditor();
            editor.append("");
            editor.append("正常行");
            editor.append("");
            
            String content = editor.show();
            checkTest("空行显示", 
                     content.contains("1:") && 
                     content.contains("2: 正常行") && 
                     content.contains("3:"), 
                     "空行显示处理错误");
        } catch (Exception e) {
            checkTest("空行显示", false, "异常: " + e.getMessage());
        }
        
        // 测试11: 特殊字符显示
        try {
            TextEditor editor = new TextEditor();
            editor.append("普通文本");
            editor.append("带\t制表符");
            editor.append("带   多个空格");
            
            String content = editor.show();
            checkTest("特殊字符显示", 
                     content.contains("普通文本") && 
                     content.contains("带\t制表符") && 
                     content.contains("带   多个空格"), 
                     "特殊字符显示错误");
        } catch (Exception e) {
            checkTest("特殊字符显示", false, "异常: " + e.getMessage());
        }
        
        // 测试12: 长文本行显示
        try {
            TextEditor editor = new TextEditor();
            String longText = "这是一个非常长的文本行，用于测试显示功能对长文本的处理能力，应该能够正确显示而不出现截断或格式错误";
            editor.append(longText);
            
            String content = editor.show();
            checkTest("长文本行显示", 
                     content.contains(longText), 
                     "长文本显示错误");
        } catch (Exception e) {
            checkTest("长文本行显示", false, "异常: " + e.getMessage());
        }
        
        // 测试13: 混合操作后的显示
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试文本");
            editor.insert(1, 3, "插入");
            editor.delete(1, 1, 2);
            
            String content = editor.show();
            checkTest("混合操作后显示", 
                     content != null && !content.isEmpty(), 
                     "混合操作后显示失败");
        } catch (Exception e) {
            checkTest("混合操作后显示", false, "异常: " + e.getMessage());
        }
        
        // 测试14: 显示不修改文件状态
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试文本");
            boolean beforeShow = editor.isModified();
            editor.show();
            boolean afterShow = editor.isModified();
            
            checkTest("显示不修改文件状态", 
                     beforeShow == afterShow, 
                     "显示操作不应该改变修改状态");
        } catch (Exception e) {
            checkTest("显示不修改文件状态", false, "异常: " + e.getMessage());
        }
    }
    
    /**
     * 测试异常情况处理
     */
    private static void testExceptionCases() {
        printTestHeader("异常情况测试");
        
        // 测试15: 行号范围无效（start > end）
        try {
            TextEditor editor = new TextEditor();
            editor.append("第1行");
            editor.append("第2行");
            editor.show(3, 1);  // 开始行大于结束行
            checkTest("行号范围无效", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("行号范围无效", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("行号范围无效", false, "抛出异常类型不正确");
        }
        
        // 测试16: 开始行号过小
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试");
            editor.show(0, 1);  // 行号从1开始
            checkTest("开始行号过小", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("开始行号过小", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("开始行号过小", false, "抛出异常类型不正确");
        }
        
        // 测试17: 结束行号过大
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试");
            editor.show(1, 5);  // 只有1行，尝试显示到第5行
            checkTest("结束行号过大", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("结束行号过大", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("结束行号过大", false, "抛出异常类型不正确");
        }
        
        // 测试18: 开始行号过大
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试");
            editor.show(3, 3);  // 只有1行，尝试从第3行开始
            checkTest("开始行号过大", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("开始行号过大", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("开始行号过大", false, "抛出异常类型不正确");
        }
        
        // 测试19: 负行号处理
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试");
            editor.show(-1, 1);  // 负行号
            checkTest("负行号处理", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("负行号处理", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("负行号处理", false, "抛出异常类型不正确");
        }
        
        // 测试20: 空文件范围显示
        try {
            TextEditor editor = new TextEditor();
            String result = editor.show(1, 1);
            checkTest("空文件范围显示", 
                     result != null && result.isEmpty(), 
                     "空文件范围显示应该返回空字符串");
        } catch (Exception e) {
            checkTest("空文件范围显示", false, "不应该抛出异常: " + e.getMessage());
        }
    }
    
    /**
     * 测试返回值验证
     */
    private static void testReturnValue() {
        printTestHeader("返回值验证测试");
        
        // 测试21: 验证show()返回值
        try {
            TextEditor editor = new TextEditor();
            editor.append("测试行1");
            editor.append("测试行2");
            
            String result = editor.show();
            checkTest("show()返回值验证", 
                     result.contains("1: 测试行1") && result.contains("2: 测试行2"), 
                     "show()返回值不正确");
        } catch (Exception e) {
            checkTest("show()返回值验证", false, "异常: " + e.getMessage());
        }
        
        // 测试22: 验证show(int, int)返回值
        try {
            TextEditor editor = new TextEditor();
            editor.append("A");
            editor.append("B");
            editor.append("C");
            
            String result = editor.show(2, 3);
            checkTest("show(range)返回值验证", 
                     result.contains("2: B") && result.contains("3: C") && !result.contains("1: A"), 
                     "show(range)返回值不正确");
        } catch (Exception e) {
            checkTest("show(range)返回值验证", false, "异常: " + e.getMessage());
        }
        
        // 测试23: 空文件show()返回值
        try {
            TextEditor editor = new TextEditor();
            String result = editor.show();
            checkTest("空文件show()返回值", 
                     result != null && result.isEmpty(), 
                     "空文件show()应该返回空字符串");
        } catch (Exception e) {
            checkTest("空文件show()返回值", false, "异常: " + e.getMessage());
        }
    }
    
    private static void checkTest(String testName, boolean condition, String errorMsg) {
        total++;
        if (condition) {
            passed++;
            System.out.printf("  ✅ %s%n", testName);
        } else {
            System.out.printf("  ❌ %s - %s%n", testName, errorMsg);
        }
    }
    
    private static void printTestHeader(String header) {
        System.out.println(header);
        System.out.println("-".repeat(header.length()));
    }
    
    private static void printResults() {
        System.out.println("\n=== Show 测试结果汇总 ===");
        System.out.printf("📊 测试用例: %d/%d 通过%n", passed, total);
        System.out.printf("📈 通过率: %.1f%%%n", (passed * 100.0 / total));
        
        if (passed == total) {
            System.out.println("🎉 Show 功能完全正常！");
        } else {
            System.out.printf("⚠️  有 %d 个测试需要修复%n", total - passed);
        }
        
        // 详细统计
        System.out.println("\n测试分类:");
        System.out.println("  📋 基础功能: 4个测试用例");
        System.out.println("  🎯 范围显示: 5个测试用例");
        System.out.println("  ⚠️  边界情况: 5个测试用例");
        System.out.println("  🚨 异常处理: 6个测试用例");
        System.out.println("  📨 返回值验证: 3个测试用例");
    }
}