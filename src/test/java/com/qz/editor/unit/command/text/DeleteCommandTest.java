package com.qz.editor.unit.command.text;

import com.qz.editor.command.impl.text.DeleteCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DeleteCommandTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("Hello World");
    }

    @Test
    void testExecute() {
        DeleteCommand command = new DeleteCommand(editor, 1, 7, 5);
        command.execute();
        
        assertEquals("Hello ", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testUndo() {
        DeleteCommand command = new DeleteCommand(editor, 1, 7, 5);
        command.execute();
        assertEquals("Hello ", editor.getLine(1));
        
        command.undo();
        assertEquals("Hello World", editor.getLine(1));
    }

    @Test
    void testDeleteBeyondBoundary() {
        DeleteCommand command = new DeleteCommand(editor, 1, 7, 10);
        assertThrows(IllegalArgumentException.class, command::execute);
    }
}