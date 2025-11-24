package com.qz.editor.unit.decorator;

import com.qz.editor.decorator.LineNumberDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

public class LineNumberDecoratorTest {
    private LineNumberDecorator decorator;

    @BeforeEach
    void setUp() {
        decorator = new LineNumberDecorator();
    }

    @Test
    void testDecorateSingleLine() {
        String result = decorator.decorateLine(1, "Hello World");
        assertEquals("  1: Hello World", result);
    }

    @Test
    void testDecorateMultipleLines() {
        List<String> lines = Arrays.asList("Line 1", "Line 2", "Line 3");
        List<String> decorated = decorator.decorateAllLines(lines);
        
        assertEquals(3, decorated.size());
        assertEquals("  1: Line 1", decorated.get(0));
        assertEquals("  2: Line 2", decorated.get(1));
        assertEquals("  3: Line 3", decorated.get(2));
    }

    @Test
    void testDecorateLineWithDifferentNumbers() {
        assertEquals("  1: First", decorator.decorateLine(1, "First"));
        assertEquals(" 10: Tenth", decorator.decorateLine(10, "Tenth"));
        assertEquals("100: Hundredth", decorator.decorateLine(100, "Hundredth"));
    }

    @Test
    void testDisabledDecorator() {
        LineNumberDecorator disabledDecorator = new LineNumberDecorator(false);
        String result = disabledDecorator.decorateLine(1, "Hello World");
        assertEquals("Hello World", result);
    }

    @Test
    void testEnableDisable() {
        decorator.disable();
        assertEquals("Hello", decorator.decorateLine(1, "Hello"));
        
        decorator.enable();
        assertEquals("  1: Hello", decorator.decorateLine(1, "Hello"));
    }

    @Test
    void testIsEnabled() {
        assertTrue(decorator.isEnabled());
        
        decorator.disable();
        assertFalse(decorator.isEnabled());
        
        decorator.enable();
        assertTrue(decorator.isEnabled());
    }

    @Test
    void testGetDescription() {
        assertEquals("行号装饰器（启用）", decorator.getDescription());
        
        decorator.disable();
        assertEquals("行号装饰器（禁用）", decorator.getDescription());
    }

    @Test
    void testEmptyLines() {
        List<String> lines = Arrays.asList("", "", "");
        List<String> decorated = decorator.decorateAllLines(lines);
        
        assertEquals(3, decorated.size());
        assertEquals("  1: ", decorated.get(0));
        assertEquals("  2: ", decorated.get(1));
        assertEquals("  3: ", decorated.get(2));
    }

    @Test
    void testSingleLineList() {
        List<String> lines = List.of("Single line");
        List<String> decorated = decorator.decorateAllLines(lines);
        
        assertEquals(1, decorated.size());
        assertEquals("  1: Single line", decorated.get(0));
    }
}
