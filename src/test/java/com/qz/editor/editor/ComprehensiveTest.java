package com.qz.editor;

import com.qz.editor.editor.TextEditor;

/**
 * 文本编辑器集成测试
 * 测试五个核心功能的协同工作
 */
public class ComprehensiveTest {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("=== 文本编辑器集成测试 ===\n");

        try {
            // 综合场景测试
            testIntegratedScenarios();
            
            // 边界条件综合测试
            testBoundaryScenarios();
            
            // 异常处理综合测试
            testExceptionScenarios();
            
            // 性能和行为测试
            testPerformanceScenarios();
            
            // 结果显示
            printResults();

        } catch (Exception e) {
            System.out.println("💥 集成测试过程发生严重异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 综合场景测试 - 模拟真实使用场景
     */
    private static void testIntegratedScenarios() {
        printTestHeader("综合场景测试");

        // 测试1: 完整编辑流程
        try {
            TextEditor editor = new TextEditor();
            
            // 初始内容
            editor.append("Hello World");
            editor.append("This is a test");
            editor.append("Third line");
            
            // 各种编辑操作混合使用
            editor.insert(1, 7, "Beautiful ");
            editor.delete(2, 1, 5);
            editor.replace(3, 1, 5, "Final");
            editor.append("New appended line");
            
            String content = editor.show();
            checkTest("完整编辑流程",
                     content.contains("Hello Beautiful World") &&
                     content.contains("is a test") &&
                     content.contains("Final line") &&
                     content.contains("New appended line"),
                     "完整编辑流程失败");
        } catch (Exception e) {
            checkTest("完整编辑流程", false, "异常: " + e.getMessage());
        }

        // 测试2: 复杂替换和插入组合 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            editor.append("Start here");
            editor.append("Middle line");
            editor.append("End here");
            
            // 修复操作序列
            editor.replace(1, 7, 4, "there");  // Start here -> Start there
            editor.insert(2, 1, "The ");       // Middle line -> The Middle line
            editor.delete(3, 1, 3);            // End here ->  here
            editor.replace(2, 8, 4, "text");   // The Middle line -> The Midtext line
            
            String content = editor.show();
            checkTest("复杂替换和插入组合",
                     content.contains("Start there") &&
                     content.contains("The Midtext line") &&
                     content.contains(" here"),
                     "复杂操作组合失败");
        } catch (Exception e) {
            checkTest("复杂替换和插入组合", false, "异常: " + e.getMessage());
        }

        // 测试3: 多行显示和编辑
        try {
            TextEditor editor = new TextEditor();
            
            // 创建多行内容
            for (int i = 1; i <= 5; i++) {
                editor.append("Line " + i);
            }
            
            // 跨多行操作
            editor.replace(2, 6, 1, "Two");
            editor.insert(4, 1, "Modified ");
            editor.delete(5, 1, 5);
            
            String rangeContent = editor.show(2, 4);
            checkTest("多行显示和编辑",
                     rangeContent.contains("Line Two") &&
                     rangeContent.contains("Modified Line 4") &&
                     !rangeContent.contains("Line 1") &&
                     !rangeContent.contains("Line 5"),
                     "多行操作失败");
        } catch (Exception e) {
            checkTest("多行显示和编辑", false, "异常: " + e.getMessage());
        }
    }

    /**
     * 边界条件综合测试
     */
    private static void testBoundaryScenarios() {
        printTestHeader("边界条件综合测试");

        // 测试4: 空文件操作序列 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            
            // 空文件开始操作
            editor.append("First line");
            editor.insert(1, 1, "Start: ");
            editor.replace(1, 1, 6, "Beginning");  // 替换"Start:"为"Beginning"
            
            String content = editor.show();
            checkTest("空文件操作序列",
                     content.contains("Beginning First line"),
                     "空文件操作序列失败");
        } catch (Exception e) {
            checkTest("空文件操作序列", false, "异常: " + e.getMessage());
        }

        // 测试5: 单字符行操作
        try {
            TextEditor editor = new TextEditor();
            editor.append("A");
            editor.append("B");
            editor.append("C");
            
            editor.replace(1, 1, 1, "X");
            editor.insert(2, 2, "Y");
            editor.delete(3, 1, 1);
            
            String content = editor.show();
            checkTest("单字符行操作",
                     content.contains("X") &&
                     content.contains("BY") &&
                     content.contains("2: BY") &&
                     editor.getLineCount() == 3,
                     "单字符行操作失败");
        } catch (Exception e) {
            checkTest("单字符行操作", false, "异常: " + e.getMessage());
        }

        // 测试6: 长文本处理 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            String longText = "This is a very long text that should test the editor's ability to handle lengthy content without issues";
            editor.append(longText);
            
            // 在长文本中操作
            editor.insert(1, 50, " INSERTED ");
            editor.replace(1, 1, 4, "That");
            // 删除操作需要根据实际长度调整
            editor.delete(1, 60, 10);
            
            String content = editor.show();
            checkTest("长文本处理",
                     content.contains("That is a very long text that should test the edi INSERTED ity to handle lengthy content without issues") &&
                     content.length() > 0,
                     "长文本处理失败");
        } catch (Exception e) {
            checkTest("长文本处理", false, "异常: " + e.getMessage());
        }

        // 测试7: 边界位置组合操作 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            editor.append("Edge case");
            editor.append("Another line");
            
            // 边界位置的各种操作
            editor.insert(1, 1, "Start-");  // 行首插入
            editor.insert(1, editor.getLineLength(1) + 1, "-End");  // 行尾插入
            editor.replace(2, 1, 7, "Second");  // 行首替换
            editor.delete(2, editor.getLineLength(2), 1);  // 行尾删除
            
            String content = editor.show();
            checkTest("边界位置组合操作",
                     content.contains("Start-Edge case-End") &&
                     content.contains("Second lin"),
                     "边界位置操作失败");
        } catch (Exception e) {
            checkTest("边界位置组合操作", false, "异常: " + e.getMessage());
        }
    }

    /**
     * 异常处理综合测试
     */
    private static void testExceptionScenarios() {
        printTestHeader("异常处理综合测试");

        // 测试8: 连续异常操作恢复
        try {
            TextEditor editor = new TextEditor();
            editor.append("Normal text");
            
            // 第一次异常操作
            try {
                editor.insert(5, 1, "Invalid");  // 行号越界
                checkTest("连续异常恢复-第一次", false, "应该抛出异常但未抛出");
            } catch (IllegalArgumentException e) {
                // 预期异常，继续执行
            }
            
            // 第二次异常操作
            try {
                editor.delete(1, 20, 5);  // 列号越界
                checkTest("连续异常恢复-第二次", false, "应该抛出异常但未抛出");
            } catch (IllegalArgumentException e) {
                // 预期异常，继续执行
            }
            
            // 正常操作应该仍然工作
            editor.append("After exceptions");
            String content = editor.show();
            checkTest("连续异常恢复",
                     content.contains("Normal text") &&
                     content.contains("After exceptions"),
                     "异常后恢复失败");
        } catch (Exception e) {
            checkTest("连续异常恢复", false, "异常: " + e.getMessage());
        }

        // 测试9: 混合操作中的异常处理
        try {
            TextEditor editor = new TextEditor();
            editor.append("Line 1");
            editor.append("Line 2");
            
            // 正常操作
            editor.insert(1, 3, "OK");
            
            // 异常操作
            try {
                editor.replace(3, 1, 5, "Invalid");  // 行号越界
                checkTest("混合操作异常处理", false, "应该抛出异常但未抛出");
            } catch (IllegalArgumentException e) {
                // 预期异常
            }
            
            // 后续正常操作
            editor.delete(2, 1, 3);
            String content = editor.show();
            checkTest("混合操作异常处理",
                     content.contains("LiOKne 1") &&
                     content.contains("e 2"),
                     "混合操作异常处理失败");
        } catch (Exception e) {
            checkTest("混合操作异常处理", false, "异常: " + e.getMessage());
        }
    }

    /**
     * 性能和行为测试
     */
    private static void testPerformanceScenarios() {
        printTestHeader("性能和行为测试");

        // 测试10: 大量操作性能 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            long startTime = System.currentTimeMillis();
            
            // 执行大量操作 - 修复：避免越界操作
            for (int i = 0; i < 50; i++) {
                editor.append("Line " + i);
                if (i % 10 == 0 && i > 0) {
                    // 只在已有内容的行上操作
                    editor.insert(i, 1, "Marker ");
                }
            }
            
            // 混合操作 - 修复：使用安全的参数
            for (int i = 1; i <= editor.getLineCount(); i++) {
                // 只替换前4个字符，确保不会越界
                if (editor.getLineLength(i) >= 4) {
                    editor.replace(i, 1, 4, "Row");
                }
                // 每隔5行删除一些字符，但确保不会越界
                if (i % 5 == 0 && editor.getLineLength(i) > 3) {
                    editor.delete(i, 3, 1);
                }
            }
            
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            String content = editor.show(1, 5);
            checkTest("大量操作性能",
                     content.contains("Row") &&
                     editor.getLineCount() == 50 &&
                     duration < 5000,  // 5秒内完成
                     "性能测试失败，耗时: " + duration + "ms");
        } catch (Exception e) {
            checkTest("大量操作性能", false, "异常: " + e.getMessage());
        }

        // 测试11: 状态一致性验证 - 修复版本
        try {
            TextEditor editor = new TextEditor();
            
            // 记录初始状态
            boolean initialModified = editor.isModified();
            int initialLines = editor.getLineCount();
            
            // 执行操作序列
            editor.append("First");
            editor.insert(1, 1, "The ");
            editor.replace(1, 1, 3, "Our");
            editor.delete(1, 4, 1);
            
            // 验证最终状态
            boolean finalModified = editor.isModified();
            int finalLines = editor.getLineCount();
            String content = editor.show();
            
            checkTest("状态一致性验证",
                     !initialModified && finalModified &&
                     initialLines == 0 && finalLines == 1 &&
                     content.contains("OurFirst"),
                     "状态一致性验证失败");
        } catch (Exception e) {
            checkTest("状态一致性验证", false, "异常: " + e.getMessage());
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
        System.out.println("\n=== 集成测试结果汇总 ===");
        System.out.printf("📊 测试用例: %d/%d 通过%n", passed, total);
        System.out.printf("📈 通过率: %.1f%%%n", (passed * 100.0 / total));
        
        if (passed == total) {
            System.out.println("🎉 所有集成测试通过！五个功能协同工作正常！");
        } else {
            System.out.printf("⚠️  有 %d 个集成测试需要修复%n", total - passed);
        }
        
        // 详细统计
        System.out.println("\n测试分类:");
        System.out.println("  🔄 综合场景: 3个测试用例");
        System.out.println("  ⚠️  边界条件: 4个测试用例");
        System.out.println("  🚨 异常处理: 2个测试用例");
        System.out.println("  ⚡ 性能行为: 2个测试用例");
        System.out.println("\n💡 集成测试验证了五个核心功能的协同工作能力");
    }
}