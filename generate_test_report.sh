#!/bin/bash

echo "📊 文本编辑器测试报告"
echo "======================"
date
echo ""

# 编译所有代码
echo "🔧 编译所有代码..."
./compile_all_tests.sh > /dev/null 2>&1

# 测试统计
total_tests=0
passed_tests=0
failed_tests=0

run_test_with_report() {
    local test_class=$1
    local test_name=$2
    
    echo "--- $test_name ---"
    if java -cp "target/classes:target/test-classes" "$test_class" 2>/dev/null; then
        echo "✅ 通过"
        ((passed_tests++))
    else
        echo "❌ 失败"
        ((failed_tests++))
    fi
    ((total_tests++))
    echo ""
}

# 编辑器层测试
echo "## 编辑器层测试"
run_test_with_report "com.qz.editor.unit.editor.TextEditorImplTest" "TextEditorImplTest"
run_test_with_report "com.qz.editor.unit.editor.TextEditorBoundaryTest" "TextEditorBoundaryTest"
run_test_with_report "com.qz.editor.unit.editor.TextEditorFileOperationTest" "TextEditorFileOperationTest"

# 文本命令测试
echo "## 文本命令测试"
run_test_with_report "com.qz.editor.unit.command.text.AppendCommandTest" "AppendCommandTest"
run_test_with_report "com.qz.editor.unit.command.text.InsertCommandTest" "InsertCommandTest"
run_test_with_report "com.qz.editor.unit.command.text.DeleteCommandTest" "DeleteCommandTest"
run_test_with_report "com.qz.editor.unit.command.text.ReplaceCommandTest" "ReplaceCommandTest"
run_test_with_report "com.qz.editor.unit.command.text.ShowCommandTest" "ShowCommandTest"

# 装饰器测试
echo "## 装饰器测试"
run_test_with_report "com.qz.editor.unit.decorator.LineNumberDecoratorTest" "LineNumberDecoratorTest"
run_test_with_report "com.qz.editor.unit.decorator.BorderDecoratorTest" "BorderDecoratorTest"
run_test_with_report "com.qz.editor.unit.decorator.DecoratedTextEditorTest" "DecoratedTextEditorTest"

# 集成测试
echo "## 集成测试"
run_test_with_report "com.qz.editor.integration.WorkspaceIntegrationTest" "WorkspaceIntegrationTest"
run_test_with_report "com.qz.editor.integration.CommandExecutorIntegrationTest" "CommandExecutorIntegrationTest"
run_test_with_report "com.qz.editor.integration.LoggingIntegrationTest" "LoggingIntegrationTest"
run_test_with_report "com.qz.editor.integration.ObserverPatternTest" "ObserverPatternTest"

# 生成报告
echo "📈 测试统计"
echo "============"
echo "总测试数: $total_tests"
echo "通过: $passed_tests"
echo "失败: $failed_tests"
echo "通过率: $((passed_tests * 100 / total_tests))%"

if [ $failed_tests -eq 0 ]; then
    echo "🎉 所有测试通过！"
else
    echo "⚠️ 有 $failed_tests 个测试失败"
fi