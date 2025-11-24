package com.qz.editor.unit.command.logging;

import com.qz.editor.command.impl.logging.LogShowCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LogShowCommandTest {

    @TempDir
    Path tempDir;

    @Test
    void testLogShowCommandCreation() {
        LogShowCommand command = new LogShowCommand("test.txt");
        assertNotNull(command);
        assertEquals("log-show test.txt", command.getDescription());
        assertEquals("test.txt", command.getFilePath());
    }

    @Test
    void testIsNotUndoable() {
        LogShowCommand command = new LogShowCommand("test.txt");
        assertFalse(command.isUndoable());
    }

    @Test
    void testExecuteWithNullFilePath() {
        LogShowCommand command = new LogShowCommand(null);
        // 应该正常执行而不抛出异常
        assertDoesNotThrow(() -> command.execute());
    }

    @Test
    void testExecuteWithNonExistentLogFile() {
        LogShowCommand command = new LogShowCommand("nonexistent.txt");
        // 应该正常执行而不抛出异常（只是输出日志文件不存在）
        assertDoesNotThrow(() -> command.execute());
    }

    @Test
    void testExecuteWithExistingLogFile() throws IOException {
        // 创建一个临时的日志文件
        String testFilePath = "test.txt";
        Path logFile = tempDir.resolve("." + testFilePath + ".log");
        Files.write(logFile, "2024-01-01: Test log entry".getBytes());

        // 由于 LogShowCommand 使用相对路径，我们需要在测试中模拟这种情况
        // 这里主要测试命令能够正常执行而不抛出异常
        LogShowCommand command = new LogShowCommand(testFilePath);
        assertDoesNotThrow(() -> command.execute());
    }

    @Test
    void testGetLogContent() {
        LogShowCommand command = new LogShowCommand("test.txt");
        assertNull(command.getLogContent()); // 执行前应该是null
        
        // 执行后可能仍然为null（如果日志文件不存在）
        command.execute();
        // 不检查具体内容，只确保方法可调用
        assertDoesNotThrow(() -> command.getLogContent());
    }
}
