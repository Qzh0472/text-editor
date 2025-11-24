package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.RedoCommand;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RedoCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testRedoCommandCreation() {
        RedoCommand command = new RedoCommand(workspace);
        assertNotNull(command);
        assertEquals("redo", command.getDescription());
    }

    @Test
    void testIsUndoable() {
        RedoCommand command = new RedoCommand(workspace);
        assertTrue(command.isUndoable());
    }

    @Test
    void testExecuteAndUndo() {
        RedoCommand command = new RedoCommand(workspace);
        // 主要测试命令能够正常执行而不抛出异常
        assertDoesNotThrow(() -> command.execute());
        assertDoesNotThrow(() -> command.undo());
    }
}
