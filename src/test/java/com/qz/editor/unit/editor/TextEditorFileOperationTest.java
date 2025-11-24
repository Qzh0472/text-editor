package com.qz.editor.unit.editor;

import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;

public class TextEditorFileOperationTest {

    @TempDir
    Path tempDir;

    @Test
    void testLoadExistingFile() throws Exception {
        Path testFile = tempDir.resolve("test.txt");
        Files.write(testFile, List.of("Line 1", "Line 2", "Line 3"));
        
        TextEditor editor = new TextEditorImpl();
        editor.load(testFile.toString());
        
        assertEquals(3, editor.getLineCount());
        assertEquals("Line 1", editor.getLine(1));
        assertFalse(editor.isModified());
        assertEquals(testFile.toString(), editor.getFilePath());
    }

    @Test
    void testLoadNonExistingFile() {
        Path nonExistingFile = tempDir.resolve("nonexistent.txt");
        
        TextEditor editor = new TextEditorImpl();
        editor.load(nonExistingFile.toString());
        
        assertEquals(0, editor.getLineCount());
        assertTrue(editor.isModified());
        assertEquals(nonExistingFile.toString(), editor.getFilePath());
    }

    @Test
    void testSaveFile() throws Exception {
        Path saveFile = tempDir.resolve("save_test.txt");
        
        TextEditor editor = new TextEditorImpl();
        editor.append("Test content");
        editor.append("Second line");
        editor.save(saveFile.toString());
        
        assertTrue(Files.exists(saveFile));
        List<String> lines = Files.readAllLines(saveFile);
        assertEquals(2, lines.size());
        assertEquals("Test content", lines.get(0));
        assertFalse(editor.isModified());
    }

    @Test
    void testUTF8Encoding() throws Exception {
        Path utf8File = tempDir.resolve("utf8_test.txt");
        String chineseText = "中文测试";
        String emojiText = "Hello 🚀 World";
        
        TextEditor editor = new TextEditorImpl();
        editor.append(chineseText);
        editor.append(emojiText);
        editor.save(utf8File.toString());
        
        // Reload to verify encoding
        TextEditor editor2 = new TextEditorImpl();
        editor2.load(utf8File.toString());
        
        assertEquals(2, editor2.getLineCount());
        assertEquals(chineseText, editor2.getLine(1));
        assertEquals(emojiText, editor2.getLine(2));
    }
}