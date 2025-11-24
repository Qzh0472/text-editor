package com.qz.editor.unit.command.text;

import com.qz.editor.command.impl.text.InsertCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InsertCommandTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("Hello World");
    }

    @Test
    void testExecute() {
        InsertCommand command = new InsertCommand(editor, 1, 7, "Beautiful ");
        command.execute();
        
        assertEquals("Hello Beautiful World", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testUndo() {
        InsertCommand command = new InsertCommand(editor, 1, 7, "Inserted");
        command.execute();
        assertEquals("Hello InsertedWorld", editor.getLine(1));
        
        command.undo();
        assertEquals("Hello World", editor.getLine(1));
    }

    @Test
    void testInsertWithNewline() {
        InsertCommand command = new InsertCommand(editor, 1, 6, "New\nLine");
        command.execute();
        
        assertEquals(2, editor.getLineCount());
        assertEquals("HelloNew", editor.getLine(1));
        assertEquals("Line World", editor.getLine(2));
    }
}
