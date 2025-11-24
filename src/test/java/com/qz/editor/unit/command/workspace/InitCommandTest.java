package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.InitCommand;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.editor.TextEditor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InitCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testCreateNewFile() {
        InitCommand command = new InitCommand(workspace, "newfile.txt");
        command.execute();
        
        assertNotNull(workspace.getActiveEditor());
        assertEquals("newfile.txt", workspace.getActiveEditor().getFilePath());
        assertTrue(workspace.getActiveEditor().isModified());
    }

    @Test
    void testCreateNewFileWithLog() {
        InitCommand command = new InitCommand(workspace, "newfile.txt", true);
        command.execute();
        
        TextEditor editor = workspace.getActiveEditor();
        assertNotNull(editor);
        assertEquals("newfile.txt", editor.getFilePath());
        assertTrue(editor.getLines().contains("# log"));
    }

    @Test
    void testUndoCreateFile() {
        InitCommand command = new InitCommand(workspace, "newfile.txt");
        command.execute();
        assertNotNull(workspace.getActiveEditor());
        
        command.undo();
        assertTrue(workspace.getEditors().isEmpty());
    }

    @Test
    void testIsUndoable() {
        InitCommand command = new InitCommand(workspace, "newfile.txt");
        assertTrue(command.isUndoable());
    }
}
