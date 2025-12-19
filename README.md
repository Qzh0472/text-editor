# 文本编辑器架构设计文档

## 2.1 系统架构

### 模块划分图
文本编辑器系统
├── 命令层 (command)
│ ├── Command (命令接口)
│ ├── CommandExecutor (命令执行器)
│ ├── CommandHistory (命令历史)
│ └── 具体命令实现
│ ├── 工作区命令 (workspace)
│ ├── 文本编辑命令 (text)
│ └── 日志命令 (logging)
├── 编辑器核心 (editor)
│ ├── Editor (编辑器接口)
│ ├── TextEditor (文本编辑器接口)
│ └── TextEditorImpl (文本编辑器实现)
├── 工作区管理 (workspace)
│ ├── Workspace (工作区核心)
│ ├── WorkspaceManager (工作区管理器)
│ └── WorkspaceMemento (工作区备忘录)
├── 日志系统 (logging)
│ ├── Logger (日志接口)
│ └── FileLogger (文件日志器)
├── 装饰器模式 (decorator)
│ ├── TextDisplayDecorator (装饰器接口)
│ ├── LineNumberDecorator (行号装饰器)
│ └── BorderDecorator (边框装饰器)
├── 观察者模式 (observer)
│ ├── EventPublisher (事件发布者)
│ ├── CommandListener (命令监听器)
│ ├── CommandEvent (命令事件)
│ └── LoggingSubscriber (日志订阅者)
└── 解析器 (parser)
└── CommandParser (命令解析器)


### 模块职责说明

**命令层 (command)**
- `Command`: 定义命令接口，支持撤销/重做操作
- `CommandExecutor`: 执行命令并管理命令历史
- `CommandHistory`: 维护撤销/重做栈
- 具体命令: 封装18个编辑器操作命令

**编辑器核心 (editor)**
- `Editor`: 定义编辑器基本操作接口
- `TextEditor`: 扩展文本编辑专用操作
- `TextEditorImpl`: 实现文本编辑核心功能，使用行数组存储

**工作区管理 (workspace)**
- `Workspace`: 管理多个编辑器实例，协调文件操作
- `WorkspaceManager`: 高级工作区功能，会话管理，状态持久化
- `WorkspaceMemento`: 备忘录模式实现工作区状态保存

**日志系统 (logging)**
- `Logger`: 日志记录接口
- `FileLogger`: 文件日志实现，记录操作历史到文件

**装饰器模式 (decorator)**
- `TextDisplayDecorator`: 文本显示装饰器接口
- `LineNumberDecorator`: 为文本添加行号显示
- `BorderDecorator`: 为文本添加边框装饰

**观察者模式 (observer)**
- `EventPublisher`: 事件发布者接口
- `CommandListener`: 命令监听器接口
- `CommandEvent`: 命令事件封装
- `LoggingSubscriber`: 日志事件订阅者

**解析器 (parser)**
- `CommandParser`: 将用户输入字符串解析为具体命令对象

### 模块依赖关系

命令层 → 编辑器核心 → 工作区管理
日志系统 ← 观察者模式 ← 命令执行器


- **正向依赖**: 命令解析器依赖命令层，命令层依赖编辑器核心
- **事件驱动**: 观察者模式实现模块间松耦合通信
- **功能增强**: 装饰器模式透明地增强编辑器显示功能

## 2.2 核心设计

### 设计模式应用说明

**1. 命令模式 (Command Pattern)**
- **应用场景**: 所有编辑器操作封装为命令对象
- **实现**: `Command` 接口定义 `execute()`, `undo()`, `isUndoable()` 方法
- **优势**: 支持操作撤销/重做，命令队列管理，日志记录

**2. 观察者模式 (Observer Pattern)**
- **应用场景**: 命令执行事件通知日志系统
- **实现**: `EventPublisher` 发布事件，`CommandListener` 订阅事件
- **优势**: 解耦命令执行和日志记录，支持多个监听器

**3. 装饰器模式 (Decorator Pattern)**
- **应用场景**: 动态增强文本显示功能
- **实现**: `TextDisplayDecorator` 接口，具体装饰器实现增强功能
- **优势**: 灵活组合显示效果，不修改原有编辑器代码

**4. 备忘录模式 (Memento Pattern)**
- **应用场景**: 工作区状态保存和恢复
- **实现**: `WorkspaceMemento` 保存状态，`Workspace` 管理状态
- **优势**: 实现工作区状态持久化，支持会话恢复


## 2.3 运行说明

### 使用的编程语言及版本
- **编程语言**: Java
- **版本要求**: Java 8 或更高版本
- **编码格式**: UTF-8

### 安装依赖的步骤
1. 确保系统已安装 Java 运行环境 (JRE) 8+
2. 下载项目文件到本地目录
3. 所有依赖库已包含在 `lib/` 目录中，无需额外安装
4. 确保有文件读写权限（用于文件操作和日志记录）

### 运行程序的命令

#### 方法1: 使用自动化测试脚本
./run_all_tests.sh

#### 方法2: 手动编译和运行测试
##### 编译测试代码
javac -cp "lib/junit-platform-console-standalone-1.9.2.jar:target/classes" -d target/test-classes src/test/java/com/qz/editor/**/*.java

##### 运行所有测试
java -jar lib/junit-platform-console-standalone-1.9.2.jar --class-path "target/classes:target/test-classes" --select-package com.qz.editor

##### 运行单元测试
java -jar lib/junit-platform-console-standalone-1.9.2.jar --class-path "target/classes:target/test-classes" --select-package com.qz.editor.unit

##### 运行集成测试
java -jar lib/junit-platform-console-standalone-1.9.2.jar --class-path "target/classes:target/test-classes" --select-package com.qz.editor.integration

## 2.4 测试文档

### 测试用例列表

#### 单元测试 

##### 命令层测试(18个测试用例)

LogOnCommandTest: 启用日志命令测试
LogOffCommandTest: 关闭日志命令测试
LogShowCommandTest: 显示日志命令测试
AppendCommandTest: 追加文本命令测试
InsertCommandTest: 插入文本命令测试
DeleteCommandTest: 删除文本命令测试
ReplaceCommandTest: 替换文本命令测试
ShowCommandTest: 显示内容命令测试
LoadCommandTest: 加载文件命令测试
SaveCommandTest: 保存文件命令测试
InitCommandTest: 创建文件命令测试
CloseCommandTest: 关闭文件命令测试
EditCommandTest: 切换文件命令测试
EditorListCommandTest: 文件列表命令测试
DirTreeCommandTest: 目录树命令测试
UndoCommandTest: 撤销命令测试
RedoCommandTest: 重做命令测试
ExitCommandTest: 退出命令测试

##### 编辑器核心测试

TextEditorImplTest: 文本编辑器实现测试
TextEditorBoundaryTest: 边界条件测试
TextEditorFileOperationTest: 文件操作测试

##### 装饰器测试

LineNumberDecoratorTest: 行号装饰器测试
BorderDecoratorTest: 边框装饰器测试
DecoratedTextEditorTest: 装饰文本编辑器测试

#### 集成测试 (27个测试用例)

##### 模块集成测试

CommandExecutorIntegrationTest: 命令执行器集成测试
LoggingIntegrationTest: 日志系统集成测试
ObserverPatternTest: 观察者模式集成测试
WorkspaceIntegrationTest: 工作区集成测试

### 测试执行结果

总测试用例数: 45个
单元测试: 18个
集成测试: 27个
通过测试数: 45个
失败测试数: 0个
测试通过率: 100%

所有测试用例均已执行并通过
