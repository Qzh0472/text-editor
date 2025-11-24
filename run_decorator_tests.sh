#!/bin/bash

echo "=== 装饰器层单元测试 ==="

# 编译
mkdir -p target/classes target/test-classes
find src/main/java -name "*.java" > main_sources.txt
javac -d target/classes @main_sources.txt
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java
find src/test/java/com/qz/editor/unit/decorator -name "*.java" > decorator_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @decorator_sources.txt

# 运行装饰器测试
echo "🚀 运行 LineNumberDecoratorTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.decorator.LineNumberDecoratorTest

echo "🚀 运行 BorderDecoratorTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.decorator.BorderDecoratorTest

echo "🚀 运行 DecoratedTextEditorTest..."
java -cp "target/classes:target/test-classes" com.qz.editor.unit.decorator.DecoratedTextEditorTest

rm -f main_sources.txt decorator_sources.txt
echo "✅ 装饰器层测试完成"