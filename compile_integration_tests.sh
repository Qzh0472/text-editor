#!/bin/bash

echo "=== 编译集成测试 ==="

# 确保主代码已编译
mkdir -p target/classes
find src/main/java -name "*.java" > main_sources.txt
javac -d target/classes @main_sources.txt
if [ $? -ne 0 ]; then
    echo "❌ 主代码编译失败"
    rm -f main_sources.txt
    exit 1
fi
rm -f main_sources.txt

# 确保测试基类已编译
mkdir -p target/test-classes
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java
if [ $? -ne 0 ]; then
    echo "❌ 测试基类编译失败"
    exit 1
fi

# 编译集成测试
find src/test/java/com/qz/editor/integration -name "*.java" > integration_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @integration_sources.txt
if [ $? -ne 0 ]; then
    echo "❌ 集成测试编译失败"
    rm -f integration_sources.txt
    exit 1
fi
rm -f integration_sources.txt

echo "✅ 集成测试编译完成"

# 运行所有集成测试
echo "=== 运行集成测试 ==="
echo "1. WorkspaceIntegrationTest:"
java -cp "target/classes:target/test-classes" com.qz.editor.integration.WorkspaceIntegrationTest
echo ""
echo "2. CommandExecutorIntegrationTest:"
java -cp "target/classes:target/test-classes" com.qz.editor.integration.CommandExecutorIntegrationTest
echo ""
echo "3. LoggingIntegrationTest:"
java -cp "target/classes:target/test-classes" com.qz.editor.integration.LoggingIntegrationTest
echo ""
echo "4. ObserverPatternTest:"
java -cp "target/classes:target/test-classes" com.qz.editor.integration.ObserverPatternTest

echo "=== 集成测试执行完成 ==="
