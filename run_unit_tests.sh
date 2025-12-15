#!/bin/bash

echo "运行单元测试..."

# 编译（如果需要）
find src/main/java -name "*.java" > sources.txt 2>/dev/null || true
find src/test/java -name "*.java" > test-sources.txt 2>/dev/null || true

javac -cp "lib/junit-platform-console-standalone-1.9.2.jar" \
      -d target/classes \
      @sources.txt

javac -cp "lib/junit-platform-console-standalone-1.9.2.jar:target/classes" \
      -d target/test-classes \
      @test-sources.txt

# 运行单元测试
java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor.unit \
  --disable-banner