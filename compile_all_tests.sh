#!/bin/bash

echo "=== 编译所有测试代码 ==="

# 清理并创建目录
rm -rf target/classes target/test-classes
mkdir -p target/classes target/test-classes

# 编译主代码
echo "🔧 编译主代码..."
find src/main/java -name "*.java" > all_sources.txt
javac -d target/classes @all_sources.txt

# 编译测试基类
echo "🔧 编译测试基类..."
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java

# 编译所有单元测试
echo "🔧 编译单元测试..."
find src/test/java/com/qz/editor/unit -name "*.java" > unit_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @unit_sources.txt

# 编译集成测试
echo "🔧 编译集成测试..."
find src/test/java/com/qz/editor/integration -name "*.java" > integration_sources.txt
javac -d target/test-classes -cp "target/classes:target/test-classes" @integration_sources.txt

# 清理临时文件
rm -f all_sources.txt unit_sources.txt integration_sources.txt

echo "✅ 所有测试代码编译完成"