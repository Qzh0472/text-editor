package com.qz.editor.editor;

import com.qz.editor.command.Command;
import java.util.List;

/**
 * 文本编辑器专用接口
 * 扩展基础编辑器接口，添加文本编辑操作
 */
public interface TextEditor extends Editor {
    
    /**
     * 在文件末尾追加一行文本
     * @param text 要追加的文本
     */
    void append(String text);
    
    /**
     * 在指定位置插入文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param text 要插入的文本
     * @throws IllegalArgumentException 如果位置越界
     */
    void insert(int line, int col, String text);
    
    /**
     * 从指定位置删除指定长度的字符
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param length 要删除的字符长度
     * @throws IllegalArgumentException 如果位置越界或长度无效
     */
    void delete(int line, int col, int length);
    
    /**
     * 替换指定位置的文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param length 要替换的字符长度
     * @param text 替换的文本
     * @throws IllegalArgumentException 如果位置越界或长度无效
     */
    void replace(int line, int col, int length, String text);
    
    /**
     * 显示指定行范围的内容
     * @param startLine 起始行号（从1开始）
     * @param endLine 结束行号（包含）
     * @return 指定范围内的行内容列表
     * @throws IllegalArgumentException 如果行号范围无效
     */
    List<String> show(int startLine, int endLine);
    
    /**
     * 执行命令
     * @param command 要执行的命令
     */
    void executeCommand(Command command);
    
    /**
     * 撤销操作
     */
    void undo();
    
    /**
     * 重做操作
     */
    void redo();
    
    /**
     * 显示全部内容
     * @return 所有行内容列表
     */
    default List<String> show() {
        return show(1, getLineCount());
    }
    
    /**
     * 获取指定行的内容
     * @param line 行号（从1开始）
     * @return 行内容
     * @throws IllegalArgumentException 如果行号越界
     */
    default String getLine(int line) {
        if (line < 1 || line > getLineCount()) {
            throw new IllegalArgumentException("行号越界: " + line);
        }
        return getLines().get(line - 1);
    }
    
    /**
     * 设置指定行的内容
     * @param line 行号（从1开始）
     * @param content 行内容
     * @throws IllegalArgumentException 如果行号越界
     */
    default void setLine(int line, String content) {
        if (line < 1 || line > getLineCount()) {
            throw new IllegalArgumentException("行号越界: " + line);
        }
        getLines().set(line - 1, content);
        setModified(true);
    }
    
    /**
     * 检查指定位置是否有效
     * @param line 行号
     * @param col 列号
     * @return true表示位置有效
     */
    default boolean isValidPosition(int line, int col) {
        if (line < 1 || line > getLineCount()) {
            return false;
        }
        String lineContent = getLines().get(line - 1);
        return col >= 1 && col <= lineContent.length() + 1;
    }
    
    /**
     * 获取指定行的长度
     * @param line 行号
     * @return 行长度
     * @throws IllegalArgumentException 如果行号越界
     */
    default int getLineLength(int line) {
        if (line < 1 || line > getLineCount()) {
            throw new IllegalArgumentException("行号越界: " + line);
        }
        return getLines().get(line - 1).length();
    }
}