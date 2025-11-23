package com.qz.editor.editor;

public interface Editor {
    void append(String text);
    void insert(int line, int col, String text);
    void delete(int line, int col, int length);
    void replace(int line, int col, int length, String text);
    String show(int startLine, int endLine);
    String show();
}
