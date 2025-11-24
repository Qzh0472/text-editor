package com.qz.editor.unit.command.text;

import com.qz.editor.command.impl.text.ReplaceCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ReplaceCommandTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("fast fox");
    }

    @Test
    void testExecute() {
        ReplaceCommand command = new ReplaceCommand(editor, 1, 1, 4, "slow");
        command.execute();
        
        assertEquals("slow fox", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testUndo() {
        ReplaceCommand command = new ReplaceCommand(editor, 1, 1, 4, "slow");
        command.execute();
        assertEquals("slow fox", editor.getLine(1));
        
        command.undo();
        assertEquals("fast fox", editor.getLine(1));
    }

    @Test
    void testReplaceWithEmpty() {
        ReplaceCommand command = new ReplaceCommand(editor, 1, 1, 4, "");
        command.execute();
        assertEquals(" fox", editor.getLine(1));
    }

    @Test
    void testInsertWithZeroLength() {
        ReplaceCommand command = new ReplaceCommand(editor, 1, 6, 0, "quick ");
        command.execute();
        assertEquals("fast quick fox", editor.getLine(1));
    }
}