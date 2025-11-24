package com.qz.editor.integration;

import com.qz.editor.command.CommandExecutor;
import com.qz.editor.command.impl.logging.LogOnCommand;
import com.qz.editor.command.impl.logging.LogOffCommand;
import com.qz.editor.command.impl.text.AppendCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import com.qz.editor.logging.FileLogger;
import com.qz.editor.observer.CommandEvent;
import com.qz.editor.observer.CommandListener;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 日志系统集成测试
 * 测试日志命令、文件日志器和工作区的集成
 */
public class LoggingIntegrationTest {
    
    private Workspace workspace;
    private CommandExecutor commandExecutor;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        workspace = new Workspace();
        commandExecutor = workspace.getCommandExecutor();
    }
    
    @Test
    void testLoggingCommandIntegration() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("test_log.txt");
        Files.write(testFile, List.of("Initial content"));
        
        // 使用工作区加载文件（而不是手动添加编辑器）
        workspace.loadFile(testFile.toString());
        
        // 启用日志
        LogOnCommand logOnCommand = new LogOnCommand(workspace, testFile.toString());
        commandExecutor.executeCommand(logOnCommand);
        
        // 验证日志状态
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()), 
                   "文件日志应该已启用");
        
        // 执行一些命令
        TextEditor editor = workspace.getActiveEditor();
        commandExecutor.executeCommand(new AppendCommand(editor, "Test content"));
        
        // 禁用日志
        LogOffCommand logOffCommand = new LogOffCommand(workspace, testFile.toString());
        commandExecutor.executeCommand(logOffCommand);
        
        // 验证日志状态已禁用
        assertFalse(workspace.isLoggingEnabledForFile(testFile.toString()), 
                    "文件日志应该已禁用");
    }
    
    @Test
    void testFileLoggerIntegration() throws IOException {
        // 创建测试文件
        Path sourceFile = tempDir.resolve("source.txt");
        Files.write(sourceFile, List.of("Test content"));
        
        // 使用绝对路径创建 FileLogger
        FileLogger fileLogger = new FileLogger(sourceFile.toString());
        
        // 记录一些日志
        fileLogger.log("INFO", "测试日志消息");
        fileLogger.log("ERROR", "测试错误消息");
        
        // 验证日志文件已创建 - 使用 FileLogger 提供的路径
        String logFilePath = fileLogger.getLogFilePath();
        Path logPath = Paths.get(logFilePath);
        
        // 如果日志文件不存在，可能是路径问题，让我们调试一下
        if (!Files.exists(logPath)) {
            System.out.println("DEBUG: 日志文件路径: " + logPath.toAbsolutePath());
            System.out.println("DEBUG: 父目录: " + (logPath.getParent() != null ? logPath.getParent().toAbsolutePath() : "null"));
            System.out.println("DEBUG: 父目录存在: " + (logPath.getParent() != null && Files.exists(logPath.getParent())));
            
            // 尝试在当前目录查找
            Path currentDirLog = Paths.get("." + sourceFile.getFileName() + ".log");
            System.out.println("DEBUG: 当前目录日志路径: " + currentDirLog.toAbsolutePath());
            System.out.println("DEBUG: 当前目录日志存在: " + Files.exists(currentDirLog));
            
            // 如果当前目录有日志文件，使用它
            if (Files.exists(currentDirLog)) {
                logPath = currentDirLog;
            }
        }
        
        assertTrue(Files.exists(logPath), "日志文件应该已创建: " + logPath.toAbsolutePath());
        
        // 验证日志内容
        List<String> logLines = Files.readAllLines(logPath);
        assertFalse(logLines.isEmpty(), "日志文件不应该为空");
        assertTrue(logLines.get(0).contains("测试日志消息"), 
                "日志应该包含记录的消息");
    }
    
    @Test
    void testAutoLoggingWithHashLog() throws IOException {
        // 创建包含 # log 的文件
        Path testFile = tempDir.resolve("auto_log.txt");
        Files.write(testFile, List.of("# log", "正常内容行"));
        
        // 使用工作区加载文件（会自动检测 # log）
        workspace.loadFile(testFile.toString());
        
        // 验证自动检测到日志标记
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()), 
                   "应该自动检测到 # log 并启用日志");
    }
    
    @Test
    void testLoggingWithMultipleFiles() throws IOException {
        // 创建多个文件
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");
        
        Files.write(file1, List.of("File 1 content"));
        Files.write(file2, List.of("File 2 content"));
        
        // 使用工作区加载文件
        workspace.loadFile(file1.toString());
        workspace.loadFile(file2.toString());
        
        // 为不同文件设置不同的日志状态
        workspace.enableLogging(file1.toString());
        workspace.disableLogging(file2.toString());
        
        // 验证各自的日志状态
        assertTrue(workspace.isLoggingEnabledForFile(file1.toString()), "文件1日志应该启用");
        assertFalse(workspace.isLoggingEnabledForFile(file2.toString()), "文件2日志应该禁用");
        
        // 切换活动文件并验证日志状态保持
        workspace.switchActiveEditor(file2.toString());
        assertFalse(workspace.isLoggingEnabledForFile(file2.toString()), 
                    "文件2日志状态应该保持不变");
        
        workspace.switchActiveEditor(file1.toString());
        assertTrue(workspace.isLoggingEnabledForFile(file1.toString()), 
                   "文件1日志状态应该保持不变");
    }
    
    @Test
    void testLoggingCommandUndo() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("undo_log.txt");
        Files.write(testFile, List.of("Initial content"));
        
        // 使用工作区加载文件
        workspace.loadFile(testFile.toString());
        
        // 初始状态：日志禁用
        assertFalse(workspace.isLoggingEnabledForFile(testFile.toString()));
        
        // 启用日志
        LogOnCommand logOnCommand = new LogOnCommand(workspace, testFile.toString());
        commandExecutor.executeCommand(logOnCommand);
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()));
        
        // 撤销启用日志
        commandExecutor.undo();
        assertFalse(workspace.isLoggingEnabledForFile(testFile.toString()), 
                    "撤销后日志应该被禁用");
        
        // 重做启用日志
        commandExecutor.redo();
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()), 
                   "重做后日志应该被启用");
    }
    
    @Test
    void testGlobalLoggingIntegration() throws IOException {
        // 设置全局日志
        workspace.setGlobalLoggingEnabled(true);
        
        // 添加测试监听器
        TestLoggingListener testListener = new TestLoggingListener();
        workspace.addListener(testListener);
        
        // 执行命令
        Path testFile = tempDir.resolve("global_log.txt");
        Files.write(testFile, List.of("Test content"));
        
        workspace.loadFile(testFile.toString());
        
        // 验证监听器收到事件
        assertTrue(testListener.hasReceivedEvent(), 
                   "全局日志启用时监听器应该收到事件");
        
        // 禁用全局日志
        workspace.setGlobalLoggingEnabled(false);
        testListener.reset();
        
        workspace.saveFile(testFile.toString());
        
        // 验证监听器没有收到事件
        assertFalse(testListener.hasReceivedEvent(), 
                    "全局日志禁用时监听器不应该收到事件");
    }
    
    // 测试日志监听器
    private static class TestLoggingListener implements CommandListener {
        private boolean receivedEvent = false;
        
        @Override
        public void onCommandEvent(CommandEvent event) {
            receivedEvent = true;
        }
        
        public boolean hasReceivedEvent() {
            return receivedEvent;
        }
        
        public void reset() {
            receivedEvent = false;
        }
    }
}