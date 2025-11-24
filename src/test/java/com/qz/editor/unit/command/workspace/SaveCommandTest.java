package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.SaveCommand;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.editor.TextEditor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SaveCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testSaveActiveFile() {
        workspace.loadFile("test.txt");
        TextEditor editor = workspace.getActiveEditor();
        editor.append("test content");
        assertTrue(editor.isModified());
        
        SaveCommand command = new SaveCommand(workspace);
        command.execute();
        
        // 保存后应该不再是修改状态
        assertFalse(editor.isModified());
    }

    @Test
    void testSaveSpecificFile() {
        workspace.loadFile("test.txt");
        TextEditor editor = workspace.getActiveEditor();
        editor.append("test content");
        
        SaveCommand command = new SaveCommand(workspace, "test.txt");
        command.execute();
        
        assertFalse(editor.isModified());
    }

    @Test
    void testIsNotUndoable() {
        SaveCommand command = new SaveCommand(workspace);
        assertFalse(command.isUndoable());
    }

    @Test
    void testGetDescription() {
        SaveCommand saveActive = new SaveCommand(workspace);
        assertEquals("save", saveActive.getDescription());
        
        SaveCommand saveSpecific = new SaveCommand(workspace, "test.txt");
        assertEquals("save test.txt", saveSpecific.getDescription());
        
        SaveCommand saveAll = new SaveCommand(workspace, "all");
        assertEquals("save all", saveAll.getDescription());
    }
}
