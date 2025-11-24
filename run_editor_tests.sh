#!/bin/bash

echo "=== 编辑器层单元测试 ==="

# 编译
mkdir -p target/classes target/test-classes
find src/main/java -name "*.java" > main_sources.txt
javac -d target/classes @main_sources.txt
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java
find src/test/java/com/qz/editor/unit/editor -name "*.java" > editor_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @editor_sources.txt

# 运行编辑器测试
echo "🚀 运行 TextEditorImplTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.editor.TextEditorImplTest

echo "🚀 运行 TextEditorBoundaryTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.editor.TextEditorBoundaryTest

echo "🚀 运行 TextEditorFileOperationTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.editor.TextEditorFileOperationTest

rm -f main_sources.txt editor_sources.txt
echo "✅ 编辑器层测试完成"