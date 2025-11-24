package com.qz.editor.unit.editor;

import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TextEditorBoundaryTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
        editor.append("Hello World");
    }

    @Test
    void testInsertAtInvalidLine() {
        assertThrows(IllegalArgumentException.class, 
            () -> editor.insert(5, 1, "text"));
    }

    @Test
    void testInsertAtInvalidColumn() {
        assertThrows(IllegalArgumentException.class,
            () -> editor.insert(1, 20, "text"));
    }

    @Test
    void testDeleteBeyondLineEnd() {
        assertThrows(IllegalArgumentException.class,
            () -> editor.delete(1, 8, 10));
    }

    @Test
    void testEmptyFileOperations() {
        TextEditor emptyEditor = new TextEditorImpl();
        
        assertThrows(IllegalArgumentException.class,
            () -> emptyEditor.insert(1, 2, "text"));
            
        assertThrows(IllegalArgumentException.class,
            () -> emptyEditor.delete(1, 1, 1));
    }

    @Test
    void testValidPositionCheck() {
        assertTrue(editor.isValidPosition(1, 1));
        assertTrue(editor.isValidPosition(1, 6));
        assertTrue(editor.isValidPosition(1, 12)); // After last char
        
        assertFalse(editor.isValidPosition(2, 1));
        assertFalse(editor.isValidPosition(1, 13));
    }
}