#!/bin/bash

echo "=== 命令层单元测试 ==="

# 编译
mkdir -p target/classes target/test-classes
find src/main/java -name "*.java" > main_sources.txt
javac -d target/classes @main_sources.txt
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java

# 运行文本命令测试
echo "--- 文本命令测试 ---"
find src/test/java/com/qz/editor/unit/command/text -name "*.java" > text_cmd_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @text_cmd_sources.txt

for test_class in AppendCommandTest InsertCommandTest DeleteCommandTest ReplaceCommandTest ShowCommandTest; do
    if find target/test-classes -name "${test_class}.class" | grep -q .; then
        echo "🚀 运行 $test_class..."
        java -cp "target/classes:target/test-classes" com.qz.editor.unit.command.text.${test_class}
    fi
done

# 运行工作区命令测试
echo "--- 工作区命令测试 ---"
find src/test/java/com/qz/editor/unit/command/workspace -name "*.java" > workspace_cmd_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @workspace_cmd_sources.txt

for test_class in LoadCommandTest SaveCommandTest InitCommandTest CloseCommandTest EditCommandTest UndoCommandTest RedoCommandTest ExitCommandTest; do
    if find target/test-classes -name "${test_class}.class" | grep -q .; then
        echo "🚀 运行 $test_class..."
        java -cp "target/classes:target/test-classes" com.qz.editor.unit.command.workspace.${test_class}
    fi
done

# 运行日志命令测试
echo "--- 日志命令测试 ---"
find src/test/java/com/qz/editor/unit/command/logging -name "*.java" > logging_cmd_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @logging_cmd_sources.txt

for test_class in LogOnCommandTest LogOffCommandTest LogShowCommandTest; do
    if find target/test-classes -name "${test_class}.class" | grep -q .; then
        echo "🚀 运行 $test_class..."
        java -cp "target/classes:target/test-classes" com.qz.editor.unit.command.logging.${test_class}
    fi
done

rm -f main_sources.txt text_cmd_sources.txt workspace_cmd_sources.txt logging_cmd_sources.txt
echo "✅ 命令层测试完成"