package com.qz.editor.test;

public class TestBase {
    protected void assertEquals(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError("Expected: " + expected + ", but was: " + actual);
        }
    }
    
    protected void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("Expected true, but was false");
        }
    }
    
    protected void assertFalse(boolean condition) {
        if (condition) {
            throw new AssertionError("Expected false, but was true");
        }
    }
    
    protected void assertThrows(Class<? extends Exception> expected, Runnable code) {
        try {
            code.run();
            throw new AssertionError("Expected exception: " + expected.getSimpleName());
        } catch (Exception e) {
            if (!expected.isInstance(e)) {
                throw new AssertionError("Expected exception: " + expected.getSimpleName() + 
                                       ", but got: " + e.getClass().getSimpleName());
            }
        }
    }
    
    protected void assertNotNull(Object object) {
        if (object == null) {
            throw new AssertionError("Expected not null, but was null");
        }
    }
}
