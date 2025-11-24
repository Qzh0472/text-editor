package com.qz.editor.unit.command.text;

import com.qz.editor.command.impl.text.ShowCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ShowCommandTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("Line 1");
        editor.append("Line 2");
        editor.append("Line 3");
    }

    @Test
    void testShowAll() {
        ShowCommand command = new ShowCommand(editor);
        command.execute();
        
        assertNotNull(command.getResult());
        assertEquals(3, command.getResult().size());
    }

    @Test
    void testShowRange() {
        ShowCommand command = new ShowCommand(editor, 2, 3);
        command.execute();
        
        assertEquals(2, command.getResult().size());
        assertTrue(command.getResult().get(0).contains("Line 2"));
        assertTrue(command.getResult().get(1).contains("Line 3"));
    }

    @Test
    void testIsNotUndoable() {
        ShowCommand command = new ShowCommand(editor);
        assertFalse(command.isUndoable());
    }

    @Test
    void testDescription() {
        ShowCommand command1 = new ShowCommand(editor);
        assertEquals("show all", command1.getDescription());
        
        ShowCommand command2 = new ShowCommand(editor, 1, 2);
        assertEquals("show 1:2", command2.getDescription());
    }
}