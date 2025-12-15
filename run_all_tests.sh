#!/bin/bash

# 文本编辑器自动化测试脚本
# 作者：qz
# 日期：2025-11-24

set -e  # 遇到错误立即退出

echo "=== 文本编辑器自动化测试套件 ==="
echo "开始时间: $(date)"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 函数：打印带颜色的消息
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 函数：检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        print_error "命令 $1 未找到，请确保已安装"
        exit 1
    fi
}

# 检查必要命令
print_info "检查系统环境..."
check_command "javac"
check_command "java"
check_command "find"

# 清理和准备
print_info "清理之前的编译结果..."
rm -rf target/classes target/test-classes
mkdir -p target/classes target/test-classes

# 编译主代码
print_info "编译主代码..."
find src/main/java -name "*.java" > sources.txt
javac -cp "lib/junit-platform-console-standalone-1.9.2.jar" \
      -d target/classes \
      @sources.txt

if [ $? -eq 0 ]; then
    print_success "主代码编译成功"
else
    print_error "主代码编译失败"
    exit 1
fi

# 编译测试代码
print_info "编译测试代码..."
find src/test/java -name "*.java" > test-sources.txt
javac -cp "lib/junit-platform-console-standalone-1.9.2.jar:target/classes" \
      -d target/test-classes \
      @test-sources.txt

if [ $? -eq 0 ]; then
    print_success "测试代码编译成功"
else
    print_error "测试代码编译失败"
    exit 1
fi

# 运行单元测试
echo ""
print_info "运行单元测试..."
java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor.unit \
  --disable-banner \
  --details tree

UNIT_TEST_RESULT=$?

# 运行集成测试
echo ""
print_info "运行集成测试..."
java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor.integration \
  --disable-banner \
  --details tree

INTEGRATION_TEST_RESULT=$?

# 运行所有测试（汇总）
echo ""
print_info "运行完整测试套件..."
java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor \
  --disable-banner \
  --details summary

ALL_TEST_RESULT=$?

# 生成测试报告
echo ""
print_info "生成测试报告..."
echo "=== 测试报告 ===" > test_report.txt
echo "生成时间: $(date)" >> test_report.txt
echo "====" >> test_report.txt

java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor \
  --disable-banner \
  --details summary >> test_report.txt 2>&1

# 结果汇总
echo ""
echo "=== 测试结果汇总 ==="
if [ $UNIT_TEST_RESULT -eq 0 ]; then
    print_success "✅ 单元测试通过"
else
    print_error "❌ 单元测试失败"
fi

if [ $INTEGRATION_TEST_RESULT -eq 0 ]; then
    print_success "✅ 集成测试通过"
else
    print_error "❌ 集成测试失败"
fi

if [ $ALL_TEST_RESULT -eq 0 ]; then
    print_success "🎉 所有测试通过！"
    echo ""
    echo "测试报告已保存到: test_report.txt"
else
    print_error "💥 部分测试失败"
    echo ""
    echo "详细错误信息请查看上面的输出或 test_report.txt"
fi

echo ""
echo "结束时间: $(date)"

# 返回最终结果
if [ $ALL_TEST_RESULT -eq 0 ]; then
    exit 0
else
    exit 1
fi