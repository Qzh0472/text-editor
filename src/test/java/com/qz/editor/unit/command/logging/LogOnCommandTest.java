package com.qz.editor.unit.command.logging;

import com.qz.editor.command.impl.logging.LogOnCommand;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LogOnCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testEnableLoggingForSpecificFile() {
        workspace.loadFile("test.txt");
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
        
        LogOnCommand command = new LogOnCommand(workspace, "test.txt");
        command.execute();
        
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testEnableLoggingForActiveFile() {
        workspace.loadFile("test.txt");
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
        
        LogOnCommand command = new LogOnCommand(workspace);
        command.execute();
        
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testUndoEnableLogging() {
        workspace.loadFile("test.txt");
        
        LogOnCommand command = new LogOnCommand(workspace, "test.txt");
        command.execute();
        assertTrue(workspace.isLoggingEnabledForFile("test.txt"));
        
        command.undo();
        assertFalse(workspace.isLoggingEnabledForFile("test.txt"));
    }

    @Test
    void testEnableGlobalLogging() {
        workspace.loadFile("test.txt");
        assertFalse(workspace.isGlobalLoggingEnabled());
        
        LogOnCommand command = new LogOnCommand(workspace, "test.txt");
        command.execute();
        
        assertTrue(workspace.isGlobalLoggingEnabled());
    }

    @Test
    void testIsUndoable() {
        LogOnCommand command = new LogOnCommand(workspace, "test.txt");
        assertTrue(command.isUndoable());
    }

    @Test
    void testGetDescription() {
        LogOnCommand commandWithPath = new LogOnCommand(workspace, "test.txt");
        assertEquals("log-on test.txt", commandWithPath.getDescription());
        
        LogOnCommand commandWithoutPath = new LogOnCommand(workspace);
        assertEquals("log-on", commandWithoutPath.getDescription());
    }
}
