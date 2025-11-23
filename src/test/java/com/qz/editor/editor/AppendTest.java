package com.qz.editor.editor;

/**
 * Append 功能专项测试
 * 测试文本追加操作的各种情况
 */
public class AppendTest {
    private static int passed = 0;
    private static int total = 0;
    
    public static void main(String[] args) {
        System.out.println("=== Append 功能专项测试 ===\n");
        
        try {
            // 基础功能测试
            testBasicAppend();
            
            // 边界情况测试
            testEdgeCases();
            
            // 性能和行为测试
            testBehavior();
            
            // 结果显示
            printResults();
            
        } catch (Exception e) {
            System.out.println("💥 测试过程发生严重异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 测试基础追加功能
     */
    private static void testBasicAppend() {
        printTestHeader("基础功能测试");
        
        TextEditor editor = new TextEditor();
        
        // 测试1: 空文件首次追加
        try {
            editor.append("第一行文本");
            checkTest("空文件首次追加", editor.getLineCount() == 1, "追加后行数应为1");
            
            String content = editor.show();
            checkTest("首次追加内容正确", content.contains("第一行文本"), "内容不匹配");
        } catch (Exception e) {
            checkTest("空文件首次追加", false, "异常: " + e.getMessage());
        }
        
        // 测试2: 多次追加
        try {
            editor.append("第二行文本");
            editor.append("第三行文本");
            checkTest("多次追加行数", editor.getLineCount() == 3, "应该有三行内容");
            
            String fullContent = editor.show();
            checkTest("多次追加内容完整", 
                     fullContent.contains("第一行文本") && 
                     fullContent.contains("第二行文本") && 
                     fullContent.contains("第三行文本"), 
                     "多次追加后内容不完整");
        } catch (Exception e) {
            checkTest("多次追加", false, "异常: " + e.getMessage());
        }
        
        // 测试3: 显示顺序正确性
        try {
            String content = editor.show();
            String[] lines = content.split("\n");
            checkTest("显示顺序正确", 
                     lines[0].contains("第一行文本") && 
                     lines[1].contains("第二行文本") && 
                     lines[2].contains("第三行文本"), 
                     "行显示顺序错误");
        } catch (Exception e) {
            checkTest("显示顺序", false, "异常: " + e.getMessage());
        }
    }
    
    /**
     * 测试边界情况和异常处理
     */
    private static void testEdgeCases() {
        printTestHeader("边界情况测试");
        
        // 测试4: 空字符串追加
        try {
            TextEditor editor = new TextEditor();
            editor.append("");  // 空字符串
            checkTest("空字符串追加", editor.getLineCount() == 1, "空字符串应该创建空行");
            
            String content = editor.show();
            // 修复：空行应该显示行号，格式为 "1: "
            checkTest("空字符串内容", content.contains("1:") && content.trim().equals("1:"), 
                     "空行应该显示为'1:'格式");
        } catch (Exception e) {
            checkTest("空字符串追加", false, "异常: " + e.getMessage());
        }
        
        // 测试5: 包含特殊字符的文本
        try {
            TextEditor editor = new TextEditor();
            String specialText = "Line with\t tabs";  // 包含制表符，去掉换行符
            editor.append(specialText);
            checkTest("特殊字符追加", editor.getLineCount() == 1, "应该成功追加包含特殊字符的文本");
        } catch (Exception e) {
            checkTest("特殊字符追加", false, "异常: " + e.getMessage());
        }
        
        // 测试6: 长文本追加
        try {
            TextEditor editor = new TextEditor();
            String longText = "This is a very long line of text that should test the handling of longer strings in the append functionality";
            editor.append(longText);
            checkTest("长文本追加", editor.getLineCount() == 1, "长文本应该成功追加");
            
            String content = editor.show();
            checkTest("长文本内容正确", content.contains(longText), "长文本内容不匹配");
        } catch (Exception e) {
            checkTest("长文本追加", false, "异常: " + e.getMessage());
        }
        
        // 测试7: null 参数处理
        try {
            TextEditor editor = new TextEditor();
            editor.append(null);
            checkTest("null参数处理", false, "应该抛出异常但未抛出");
        } catch (IllegalArgumentException e) {
            checkTest("null参数处理", true, "正确抛出异常");
        } catch (Exception e) {
            checkTest("null参数处理", false, "抛出异常类型不正确: " + e.getClass().getSimpleName());
        }
    }
    
    /**
     * 测试行为特性
     */
    private static void testBehavior() {
        printTestHeader("行为特性测试");
        
        // 测试8: 修改状态标记
        try {
            TextEditor editor = new TextEditor();
            boolean beforeAppend = editor.isModified();
            editor.append("测试文本");
            boolean afterAppend = editor.isModified();
            
            checkTest("修改状态更新", 
                     !beforeAppend && afterAppend, 
                     "追加操作后修改状态应该变为true");
        } catch (Exception e) {
            checkTest("修改状态标记", false, "异常: " + e.getMessage());
        }
        
        // 测试9: 连续大量追加
        try {
            TextEditor editor = new TextEditor();
            int initialCount = editor.getLineCount();
            
            // 连续追加10行
            for (int i = 1; i <= 10; i++) {
                editor.append("Line " + i);
            }
            
            checkTest("连续大量追加", 
                     editor.getLineCount() == initialCount + 10, 
                     "连续追加后行数不正确");
                     
            String content = editor.show();
            checkTest("连续追加内容正确", 
                     content.contains("Line 1") && content.contains("Line 10"), 
                     "连续追加内容缺失");
        } catch (Exception e) {
            checkTest("连续大量追加", false, "异常: " + e.getMessage());
        }
        
        // 测试10: 混合操作后的追加
        try {
            TextEditor editor = new TextEditor();
            editor.append("第一行");
            editor.insert(1, 3, "INSERTED");  // 先插入
            editor.append("最后一行");         // 再追加
            
            checkTest("混合操作后追加", editor.getLineCount() == 2, "行数应该为2");
            
            String content = editor.show();
            checkTest("混合操作内容正确", 
                     content.contains("INSERTED") && content.contains("最后一行"), 
                     "混合操作后内容不正确");
        } catch (Exception e) {
            checkTest("混合操作后追加", false, "异常: " + e.getMessage());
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
        System.out.println("\n=== Append 测试结果汇总 ===");
        System.out.printf("📊 测试用例: %d/%d 通过%n", passed, total);
        System.out.printf("📈 通过率: %.1f%%%n", (passed * 100.0 / total));
        
        if (passed == total) {
            System.out.println("🎉 Append 功能完全正常！");
        } else {
            System.out.printf("⚠️  有 %d 个测试需要修复%n", total - passed);
        }
        
        // 详细统计
        System.out.println("\n测试分类:");
        System.out.println("  📋 基础功能: 3个测试用例");
        System.out.println("  ⚠️  边界情况: 4个测试用例"); 
        System.out.println("  🔄 行为特性: 3个测试用例");
    }
}
