package com.qz.editor.unit.decorator;

import com.qz.editor.decorator.DecoratedTextEditor;
import com.qz.editor.decorator.LineNumberDecorator;
import com.qz.editor.decorator.BorderDecorator;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class DecoratedTextEditorTest {
    private TextEditor baseEditor;
    private DecoratedTextEditor decoratedEditor;

    @BeforeEach
    void setUp() {
        baseEditor = new TextEditorImpl();
        decoratedEditor = new DecoratedTextEditor(baseEditor);
    }

    @Test
    void testConstructor() {
        assertNotNull(decoratedEditor);
        assertNull(decoratedEditor.getDisplayDecorator()); // 初始为null
        
        LineNumberDecorator decorator = new LineNumberDecorator();
        DecoratedTextEditor withDecorator = new DecoratedTextEditor(baseEditor, decorator);
        assertEquals(decorator, withDecorator.getDisplayDecorator());
    }

    @Test
    void testShowWithNoDecorator() {
        baseEditor.append("Line 1");
        baseEditor.append("Line 2");
        
        List<String> result = decoratedEditor.show(1, 2);
        assertEquals(2, result.size());
        assertEquals("1: Line 1", result.get(0));
        assertEquals("2: Line 2", result.get(1));
    }

    @Test
    void testShowWithLineNumberDecorator() {
        baseEditor.append("Hello");
        baseEditor.append("World");
        
        LineNumberDecorator lineDecorator = new LineNumberDecorator();
        decoratedEditor.setDisplayDecorator(lineDecorator);
        
        List<String> result = decoratedEditor.show(1, 2);
        assertEquals(2, result.size());
        assertEquals("  1: 1: Hello", result.get(0)); // 注意：这里会双重装饰
        assertEquals("  2: 2: World", result.get(1));
    }

    @Test
    void testShowWithBorderDecorator() {
        baseEditor.append("Test Line");
        
        BorderDecorator borderDecorator = new BorderDecorator();
        decoratedEditor.setDisplayDecorator(borderDecorator);
        
        List<String> result = decoratedEditor.show(1, 1);
        // 应该包含边框
        assertTrue(result.size() >= 3); // 顶边框 + 内容 + 底边框
        assertTrue(result.get(0).startsWith("┌"));
        assertTrue(result.get(result.size() - 1).startsWith("└"));
    }

    @Test
    void testAddDecorator() {
        LineNumberDecorator lineDecorator = new LineNumberDecorator();
        decoratedEditor.addDecorator(lineDecorator);
        
        assertEquals(lineDecorator, decoratedEditor.getDisplayDecorator());
    }

    @Test
    void testAddBorderDecoratorAsOuter() {
        LineNumberDecorator lineDecorator = new LineNumberDecorator();
        decoratedEditor.addDecorator(lineDecorator);
        
        BorderDecorator borderDecorator = new BorderDecorator();
        decoratedEditor.addDecorator(borderDecorator);
        
        // 边框装饰器应该在最外层
        assertEquals(borderDecorator, decoratedEditor.getDisplayDecorator());
        assertEquals(lineDecorator, borderDecorator.getDecorator());
    }

    @Test
    void testClearDecorators() {
        LineNumberDecorator decorator = new LineNumberDecorator();
        decoratedEditor.setDisplayDecorator(decorator);
        assertNotNull(decoratedEditor.getDisplayDecorator());
        
        decoratedEditor.clearDecorators();
        assertNull(decoratedEditor.getDisplayDecorator());
    }

    @Test
    void testDelegateMethods() {
        // 测试委托方法是否正常工作
        decoratedEditor.append("Test");
        assertEquals(1, decoratedEditor.getLineCount());
        assertEquals("Test", decoratedEditor.getLine(1));
        
        decoratedEditor.setModified(true);
        assertTrue(decoratedEditor.isModified());
        
        decoratedEditor.setFilePath("test.txt");
        assertEquals("test.txt", decoratedEditor.getFilePath());
    }

    @Test
    void testToString() {
        String result = decoratedEditor.toString();
        assertTrue(result.contains("DecoratedTextEditor"));
        assertTrue(result.contains("baseEditor"));
        assertTrue(result.contains("decorator=无"));
        
        LineNumberDecorator decorator = new LineNumberDecorator();
        decoratedEditor.setDisplayDecorator(decorator);
        
        result = decoratedEditor.toString();
        assertTrue(result.contains("行号装饰器"));
    }

    @Test
    void testEditOperations() {
        // 测试编辑操作是否委托给基础编辑器
        decoratedEditor.append("Initial");
        assertEquals("Initial", baseEditor.getLine(1));
        
        decoratedEditor.insert(1, 8, " text");
        assertEquals("Initial text", baseEditor.getLine(1));
        
        decoratedEditor.delete(1, 1, 8);
        assertEquals("text", baseEditor.getLine(1));
        
        decoratedEditor.replace(1, 1, 4, "new");
        assertEquals("new", baseEditor.getLine(1));
    }

    @Test
    void testFileOperations() {
        // 测试文件操作是否委托给基础编辑器
        assertDoesNotThrow(() -> decoratedEditor.load("test.txt"));
        assertDoesNotThrow(() -> decoratedEditor.save("test.txt"));
    }
}
