#!/bin/bash

echo "=== 文本编辑器单元测试 ==="

# 编译主代码
echo "🔧 编译主代码..."
mkdir -p target/classes
find src/main/java -name "*.java" > main_sources.txt
javac -d target/classes @main_sources.txt
rm -f main_sources.txt

# 编译测试基类
echo "🔧 编译测试基类..."
mkdir -p target/test-classes
javac -d target/test-classes -cp target/classes src/test/java/com/qz/editor/test/TestBase.java

# 运行不同类别的单元测试
run_test_category() {
    local category=$1
    local category_name=$2
    
    echo ""
    echo "=== $category_name 测试 ==="
    
    # 编译该类别的测试
    find src/test/java/com/qz/editor/unit/$category -name "*.java" > ${category}_sources.txt
    if [ -s ${category}_sources.txt ]; then
        javac -d target/test-classes -cp "target/classes:target/test-classes" @${category}_sources.txt
        
        # 运行所有有main方法的测试
        find src/test/java/com/qz/editor/unit/$category -name "*Test.java" | while read test_file; do
            class_name=$(echo "$test_file" | sed 's|src/test/java/||' | sed 's|.java||' | sed 's|/|.|g')
            class_file="target/test-classes/$(echo "$class_name" | sed 's|\.|/|g').class"
            
            if [ -f "$class_file" ]; then
                # 检查是否有main方法
                if javap -cp target/test-classes "$class_name" | grep -q "public static void main"; then
                    echo "🚀 运行: $class_name"
                    java -cp "target/classes:target/test-classes" "$class_name"
                    echo ""
                fi
            fi
        done
    else
        echo "⚠️ 没有找到 $category_name 测试"
    fi
    rm -f ${category}_sources.txt
}

# 运行各层单元测试
run_test_category "editor" "编辑器层"
run_test_category "command/text" "文本命令层"
run_test_category "command/workspace" "工作区命令层" 
run_test_category "command/logging" "日志命令层"
run_test_category "decorator" "装饰器层"

echo "=== 单元测试执行完成 ==="