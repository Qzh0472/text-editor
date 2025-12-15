#!/bin/bash

echo "运行集成测试..."

# 运行集成测试
java -jar lib/junit-platform-console-standalone-1.9.2.jar \
  --class-path "target/classes:target/test-classes" \
  --select-package com.qz.editor.integration \
  --disable-banner