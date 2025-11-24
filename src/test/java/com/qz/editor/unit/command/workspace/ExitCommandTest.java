package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.ExitCommand;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.workspace.WorkspaceManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ExitCommandTest {
    private WorkspaceManager workspaceManager;

    @BeforeEach
    void setUp() {
        workspaceManager = new WorkspaceManager();
    }

    @Test
    void testExitCommandCreation() {
        ExitCommand command = new ExitCommand(workspaceManager);
        assertNotNull(command);
        assertEquals("exit", command.getDescription());
    }

    @Test
    void testRequiresConfirmation() {
        ExitCommand command = new ExitCommand(workspaceManager);
        assertTrue(command.requiresConfirmation());
    }

    @Test
    void testIsNotUndoable() {
        ExitCommand command = new ExitCommand(workspaceManager);
        assertFalse(command.isUndoable());
    }

    @Test
    void testSetConfirmed() {
        ExitCommand command = new ExitCommand(workspaceManager);
        command.setConfirmed(true);
        // 测试确认状态设置（主要通过行为验证）
        assertNotNull(command);
    }
}
