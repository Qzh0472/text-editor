package com.qz.editor.editor;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本编辑器实现类
 */
public class TextEditor implements Editor {
    private List<String> lines;
    private boolean modified;
    private String filePath;

    public TextEditor() {
        this.lines = new ArrayList<>();
        this.modified = false;
        this.filePath = null;
        // 初始为空，不添加空行
    }

    @Override
    public void append(String text) {
        if (text == null) {
            throw new IllegalArgumentException("追加的文本不能为null");
        }
        lines.add(text);
        setModified(true);
        System.out.println("已追加文本: " + text);
    }

    @Override
    public void insert(int line, int col, String text) {
        validatePosition(line, col, true);  // 改为true，允许在行尾插入
        if (text == null) {
            throw new IllegalArgumentException("插入的文本不能为null");
        }
        
        // 如果文件为空，直接添加为第一行
        if (lines.isEmpty()) {
            if (line == 1 && col == 1) {
                lines.add(text);
            } else {
                throw new IllegalArgumentException("空文件只能在1:1位置插入");
            }
        } else {
            String currentLine = lines.get(line - 1);
            // 如果插入位置超过当前行长度，用空格填充
            if (col - 1 > currentLine.length()) {
                // 用空格填充到插入位置
                currentLine = String.format("%-" + (col - 1) + "s", currentLine).replace(' ', ' ');
            }
            String newLine = currentLine.substring(0, col - 1) + text + currentLine.substring(col - 1);
            lines.set(line - 1, newLine);
        }
        setModified(true);
        System.out.println(String.format("在第%d行第%d列插入文本: %s", line, col, text));
    }

    @Override
    public void delete(int line, int col, int length) {
        validatePosition(line, col, true);
        if (length <= 0) {
            throw new IllegalArgumentException("删除长度必须大于0");
        }
        
        String currentLine = lines.get(line - 1);
        int lineLength = currentLine.length();
        
        if (col - 1 + length > lineLength) {
            throw new IllegalArgumentException("删除长度超出行尾");
        }
        
        String newLine = currentLine.substring(0, col - 1) + currentLine.substring(col - 1 + length);
        lines.set(line - 1, newLine);
        setModified(true);
        System.out.println(String.format("从第%d行第%d列删除%d个字符", line, col, length));
    }

    @Override
    public void replace(int line, int col, int length, String text) {
        // 参数基础校验
        if (text == null) {
            throw new IllegalArgumentException("替换文本不能为null");
        }
        if (length < 0) {
            throw new IllegalArgumentException("替换长度不能为负数");
        }
        
        // 特殊情况处理：长度为0的替换相当于插入
        if (length == 0) {
            insert(line, col, text);
            return;
        }
        
        // 特殊情况处理：空文本替换相当于删除
        if (text.isEmpty()) {
            delete(line, col, length);
            return;
        }
        
        // 正常替换操作：先删除，再插入
        validatePosition(line, col, true);
        
        String currentLine = lines.get(line - 1);
        int lineLength = currentLine.length();
        
        // 检查删除范围是否有效
        if (col - 1 + length > lineLength) {
            throw new IllegalArgumentException(
                String.format("替换长度超出行尾: 行%d只有%d个字符，试图从位置%d替换%d个字符", 
                            line, lineLength, col, length));
        }
        
        // 执行替换：删除旧文本，插入新文本
        String before = currentLine.substring(0, col - 1);
        String after = currentLine.substring(col - 1 + length);
        String newLine = before + text + after;
        
        lines.set(line - 1, newLine);
        setModified(true);
        
        System.out.println(String.format("在第%d行第%d列替换%d个字符为: %s", 
                                       line, col, length, text));
    }

    @Override
    public String show(int startLine, int endLine) {
        if (lines.isEmpty()) {
            System.out.println("文件为空");
            return "";
        }
        
        if (startLine < 1 || endLine > lines.size() || startLine > endLine) {
            throw new IllegalArgumentException("行号范围无效");
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = startLine - 1; i < endLine; i++) {
            result.append(String.format("%d: %s\n", i + 1, lines.get(i)));
        }
        
        String output = result.toString().trim();
        System.out.println("显示内容:\n" + output);
        return output;
    }

    @Override
    public String show() {
        if (lines.isEmpty()) {
            System.out.println("文件为空");
            return "";
        }
        return show(1, lines.size());
    }

    private void validatePosition(int line, int col, boolean allowEnd) {
        if (lines.isEmpty()) {
            // 空文件只能在第1行第1列操作
            if (line != 1 || col != 1) {
                throw new IllegalArgumentException("空文件只能在1:1位置操作");
            }
            return;
        }
        
        if (line < 1 || line > lines.size()) {
            throw new IllegalArgumentException("行号越界: 有效范围1-" + lines.size() + "，输入" + line);
        }
        
        String currentLine = lines.get(line - 1);
        int maxCol = allowEnd ? currentLine.length() + 1 : currentLine.length();
        
        if (col < 1 || col > maxCol) {
            throw new IllegalArgumentException(
                String.format("列号越界: 行%d的有效列范围1-%d，输入%d", line, maxCol, col));
        }
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    /**
     * 获取总行数（用于测试）
     */
    public int getLineCount() {
        return lines.size();
    }
    
    /**
     * 获取指定行的长度（用于测试）
     */
    public int getLineLength(int line) {
        validatePosition(line, 1, true);
        return lines.get(line - 1).length();
    }
}
