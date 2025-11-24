package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.EditCommand;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EditCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testSwitchActiveEditor() {
        // 加载两个文件
        workspace.loadFile("file1.txt");
        workspace.loadFile("file2.txt");
        
        EditCommand command = new EditCommand(workspace, "file2.txt");
        command.execute();
        
        assertEquals("file2.txt", workspace.getActiveEditor().getFilePath());
    }

    @Test
    void testUndoSwitch() {
        // 加载两个文件
        workspace.loadFile("file1.txt");
        workspace.loadFile("file2.txt");
        String originalFile = workspace.getActiveEditor().getFilePath();
        
        EditCommand command = new EditCommand(workspace, "file2.txt");
        command.execute();
        assertEquals("file2.txt", workspace.getActiveEditor().getFilePath());
        
        command.undo();
        assertEquals(originalFile, workspace.getActiveEditor().getFilePath());
    }

    @Test
    void testIsUndoable() {
        workspace.loadFile("file1.txt");
        workspace.loadFile("file2.txt");
        EditCommand command = new EditCommand(workspace, "file2.txt");
        command.execute(); // 必须先执行才能设置 previousActiveFile
        assertTrue(command.isUndoable());
    }
}
