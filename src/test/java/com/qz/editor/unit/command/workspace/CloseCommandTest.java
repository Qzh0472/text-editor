package com.qz.editor.unit.command.workspace;

import com.qz.editor.command.impl.workspace.CloseCommand;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.editor.TextEditor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CloseCommandTest {
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
    }

    @Test
    void testCloseSpecificFile() {
        // 加载一个文件
        workspace.loadFile("test.txt");
        assertNotNull(workspace.getActiveEditor());
        
        CloseCommand command = new CloseCommand(workspace, "test.txt");
        command.execute();
        
        // 文件应该被关闭
        assertTrue(workspace.getEditors().isEmpty());
    }

    @Test
    void testCloseActiveFile() {
        // 加载一个文件
        workspace.loadFile("test.txt");
        assertNotNull(workspace.getActiveEditor());
        
        CloseCommand command = new CloseCommand(workspace);
        command.execute();
        
        // 活动文件应该被关闭
        assertTrue(workspace.getEditors().isEmpty());
    }

    @Test
    void testUndoCloseSpecificFile() {
        // 加载一个文件
        TextEditor editor = workspace.loadFile("test.txt");
        editor.append("test content");
        
        CloseCommand command = new CloseCommand(workspace, "test.txt");
        command.execute();
        assertTrue(workspace.getEditors().isEmpty());
        
        command.undo();
        // 文件应该被重新加载
        assertFalse(workspace.getEditors().isEmpty());
        assertEquals("test.txt", workspace.getActiveEditor().getFilePath());
    }

    @Test
    void testIsUndoable() {
        CloseCommand commandWithPath = new CloseCommand(workspace, "test.txt");
        assertTrue(commandWithPath.isUndoable());
        
        CloseCommand commandWithoutPath = new CloseCommand(workspace);
        assertFalse(commandWithoutPath.isUndoable());
    }
}
