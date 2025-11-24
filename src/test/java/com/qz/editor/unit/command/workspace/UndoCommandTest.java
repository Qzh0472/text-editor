package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.UndoCommand;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UndoCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testUndoCommandCreation() {
        UndoCommand command = new UndoCommand(workspace);
        assertNotNull(command);
        assertEquals("undo", command.getDescription());
    }

    @Test
    void testIsUndoable() {
        UndoCommand command = new UndoCommand(workspace);
        assertTrue(command.isUndoable());
    }

    @Test
    void testExecuteAndUndo() {
        UndoCommand command = new UndoCommand(workspace);
        // 主要测试命令能够正常执行而不抛出异常
        assertDoesNotThrow(() -> command.execute());
        assertDoesNotThrow(() -> command.undo());
    }
}
