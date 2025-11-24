package com.qz.editor.unit.decorator;

import com.qz.editor.decorator.BorderDecorator;
import com.qz.editor.decorator.LineNumberDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

public class BorderDecoratorTest {
    private BorderDecorator decorator;

    @BeforeEach
    void setUp() {
        decorator = new BorderDecorator();
    }

    @Test
    void testDecorateSingleLine() {
        String result = decorator.decorateLine(1, "Hello");
        // 默认边框宽度80，内容长度5，需要填充的空格数 = 80 - 5 - 4 = 71
        assertTrue(result.startsWith("│ Hello"));
        assertTrue(result.endsWith("│"));
        assertEquals(80, result.length());
    }

    @Test
    void testDecorateMultipleLines() {
        List<String> lines = Arrays.asList("Line 1", "Line 2");
        List<String> decorated = decorator.decorateAllLines(lines);
        
        // 应该包含：顶边框 + 2行内容 + 底边框 = 4行
        assertEquals(4, decorated.size());
        
        // 检查顶边框
        assertTrue(decorated.get(0).startsWith("┌"));
        assertTrue(decorated.get(0).endsWith("┐"));
        
        // 检查内容行
        assertTrue(decorated.get(1).startsWith("│ Line 1"));
        assertTrue(decorated.get(1).endsWith("│"));
        assertTrue(decorated.get(2).startsWith("│ Line 2"));
        assertTrue(decorated.get(2).endsWith("│"));
        
        // 检查底边框
        assertTrue(decorated.get(3).startsWith("└"));
        assertTrue(decorated.get(3).endsWith("┘"));
    }

    @Test
    void testCustomBorderWidth() {
        BorderDecorator customDecorator = new BorderDecorator(null, 40);
        String result = customDecorator.decorateLine(1, "Test");
        assertEquals(40, result.length());
    }

    @Test
    void testWithInnerDecorator() {
        LineNumberDecorator innerDecorator = new LineNumberDecorator();
        BorderDecorator borderWithInner = new BorderDecorator(innerDecorator, 60);
        
        List<String> lines = Arrays.asList("Hello", "World");
        List<String> decorated = borderWithInner.decorateAllLines(lines);
        
        assertEquals(4, decorated.size()); // 边框 + 2行 + 边框
        
        // 检查是否包含了行号
        String firstLine = decorated.get(1);
        assertTrue(firstLine.contains("1: Hello"));
        assertTrue(firstLine.startsWith("│"));
        assertTrue(firstLine.endsWith("│"));
    }

    @Test
    void testLongContent() {
        String longText = "This is a very long line of text that might exceed the border width";
        String result = decorator.decorateLine(1, longText);
        
        // 即使内容很长，也应该正确格式化
        assertTrue(result.startsWith("│ " + longText));
        assertTrue(result.endsWith(" │"));
    }

    @Test
    void testEmptyContent() {
        String result = decorator.decorateLine(1, "");
        assertTrue(result.startsWith("│ "));
        assertTrue(result.endsWith(" │"));
        assertEquals(80, result.length());
    }

    @Test
    void testGetDescription() {
        assertEquals("边框装饰器（宽度：80）", decorator.getDescription());
        
        BorderDecorator custom = new BorderDecorator(null, 100);
        assertEquals("边框装饰器（宽度：100）", custom.getDescription());
    }

    @Test
    void testGettersAndSetters() {
        assertEquals(80, decorator.getBorderWidth());
        
        decorator.setBorderWidth(50);
        assertEquals(50, decorator.getBorderWidth());
        
        LineNumberDecorator inner = new LineNumberDecorator();
        decorator.setDecorator(inner);
        assertEquals(inner, decorator.getDecorator());
    }

    @Test
    void testConstructorVariants() {
        BorderDecorator defaultConstructor = new BorderDecorator();
        assertEquals(80, defaultConstructor.getBorderWidth());
        assertNull(defaultConstructor.getDecorator());
        
        LineNumberDecorator inner = new LineNumberDecorator();
        BorderDecorator withDecorator = new BorderDecorator(inner);
        assertEquals(inner, withDecorator.getDecorator());
        
        BorderDecorator custom = new BorderDecorator(inner, 120);
        assertEquals(inner, custom.getDecorator());
        assertEquals(120, custom.getBorderWidth());
    }
}
