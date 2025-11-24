package com.qz.editor.unit.command.logging;

import com.qz.editor.command.impl.logging.LogOffCommand;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.editor.TextEditor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LogOffCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testDisableLoggingForSpecificFile() {
        // 加载一个文件并启用日志
        workspace.loadFile("test.txt");
        workspace.enableLogging("test.txt");
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
        
        LogOffCommand command = new LogOffCommand(workspace, "test.txt");
        command.execute();
        
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testDisableLoggingForActiveFile() {
        // 加载一个文件并启用日志
        TextEditor editor = workspace.loadFile("test.txt");
        workspace.enableLogging("test.txt");
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
        
        LogOffCommand command = new LogOffCommand(workspace);
        command.execute();
        
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testUndoDisableLogging() {
        // 启用日志然后禁用
        workspace.loadFile("test.txt");
        workspace.enableLogging("test.txt");
        
        LogOffCommand command = new LogOffCommand(workspace, "test.txt");
        command.execute();
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
        
        command.undo();
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testIsUndoableWhenLoggingWasEnabled() {
        workspace.loadFile("test.txt");
        workspace.enableLogging("test.txt");
        
        LogOffCommand command = new LogOffCommand(workspace, "test.txt");
        command.execute();
        assertTrue(command.isUndoable());
    }

    @Test
    void testIsNotUndoableWhenLoggingWasDisabled() {
        workspace.loadFile("test.txt");
        // 不启用日志，默认是禁用的
        
        LogOffCommand command = new LogOffCommand(workspace, "test.txt");
        command.execute();
        assertFalse(command.isUndoable());
    }

    @Test
    void testGetDescription() {
        LogOffCommand commandWithPath = new LogOffCommand(workspace, "test.txt");
        assertEquals("log-off test.txt", commandWithPath.getDescription());
        
        LogOffCommand commandWithoutPath = new LogOffCommand(workspace);
        assertEquals("log-off", commandWithoutPath.getDescription());
    }
}
