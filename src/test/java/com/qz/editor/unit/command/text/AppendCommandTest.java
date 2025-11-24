package com.qz.editor.unit.command.text;

import com.qz.editor.command.impl.text.AppendCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AppendCommandTest {
    private TextEditor editor;
    private AppendCommand command;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("Initial line");
    }

    @Test
    void testExecute() {
        command = new AppendCommand(editor, "New appended line");
        command.execute();
        
        assertEquals(2, editor.getLineCount());
        assertEquals("New appended line", editor.getLine(2));
        assertTrue(editor.isModified());
    }

    @Test
    void testUndo() {
        command = new AppendCommand(editor, "To be removed");
        command.execute();
        assertEquals(2, editor.getLineCount());
        
        command.undo();
        assertEquals(1, editor.getLineCount());
        assertEquals("Initial line", editor.getLine(1));
    }

    @Test
    void testDescription() {
        command = new AppendCommand(editor, "test text");
        assertEquals("append \"test text\"", command.getDescription());
    }

    @Test
    void testIsUndoable() {
        command = new AppendCommand(editor, "text");
        assertTrue(command.isUndoable());
    }
}