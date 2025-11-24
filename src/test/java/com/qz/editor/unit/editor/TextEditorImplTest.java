package com.qz.editor.unit.editor;

import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TextEditorImplTest {
    private TextEditor editor;

    @BeforeEach
    void setUp() {
        editor = new TextEditorImpl();
    }

    @Test
    void testAppend() {
        editor.append("Line 1");
        editor.append("Line 2");
        
        assertEquals(2, editor.getLineCount());
        assertEquals("Line 1", editor.getLine(1));
        assertEquals("Line 2", editor.getLine(2));
        assertTrue(editor.isModified());
    }

    @Test
    void testInsert() {
        editor.append("Hello World");
        editor.insert(1, 7, "Beautiful ");
        
        assertEquals("Hello Beautiful World", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testDelete() {
        editor.append("Hello World");
        editor.delete(1, 7, 5);
        
        assertEquals("Hello ", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testReplace() {
        editor.append("fast fox");
        editor.replace(1, 1, 4, "slow");
        
        assertEquals("slow fox", editor.getLine(1));
        assertTrue(editor.isModified());
    }

    @Test
    void testShow() {
        editor.append("Line 1");
        editor.append("Line 2");
        editor.append("Line 3");
        
        var result = editor.show(2, 3);
        assertEquals(2, result.size());
        assertTrue(result.get(0).contains("Line 2"));
        assertTrue(result.get(1).contains("Line 3"));
    }
}