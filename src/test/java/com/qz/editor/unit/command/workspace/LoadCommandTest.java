package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.LoadCommand;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoadCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testLoadFile() {
        LoadCommand command = new LoadCommand(workspace, "test.txt");
        command.execute();
        
        assertNotNull(workspace.getActiveEditor());
        assertEquals("test.txt", workspace.getActiveEditor().getFilePath());
    }

    @Test
    void testUndoLoadFile() {
        LoadCommand command = new LoadCommand(workspace, "test.txt");
        command.execute();
        assertNotNull(workspace.getActiveEditor());
        
        command.undo();
        assertTrue(workspace.getEditors().isEmpty());
    }

    @Test
    void testIsUndoable() {
        LoadCommand command = new LoadCommand(workspace, "test.txt");
        assertTrue(command.isUndoable());
    }
}
