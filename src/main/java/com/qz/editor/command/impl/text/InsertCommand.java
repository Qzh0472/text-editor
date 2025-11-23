package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;

/**
 * 插入文本命令
 */
public class InsertCommand implements Command {
    
    private TextEditor editor;
    private int line;
    private int column;
    private String text;
    private String originalLine; // 用于撤销操作
    
    public InsertCommand(TextEditor editor, int line, int column, String text) {
        this.editor = editor;
        this.line = line;
        this.column = column;
        this.text = text;
    }
    
    @Override
    public void execute() {
        if (editor == null) {
            throw new IllegalStateException("编辑器未初始化");
        }
        if (text == null) {
            throw new IllegalArgumentException("插入文本不能为null");
        }
        
        // 验证位置有效性
        if (!editor.isValidPosition(line, column)) {
            throw new IllegalArgumentException(
                String.format("插入位置无效: 行%d, 列%d", line, column));
        }
        
        // 保存原始行内容用于撤销
        if (line >= 1 && line <= editor.getLineCount()) {
            originalLine = editor.getLine(line);
        }
        
        // 执行插入操作
        editor.insert(line, column, text);
    }
    
    @Override
    public void undo() {
        if (editor == null || originalLine == null) return;
        
        // 恢复原始行内容
        if (line >= 1 && line <= editor.getLineCount()) {
            // 获取当前行（插入后的行）
            String currentLine = editor.getLine(line);
            
            // 计算插入文本的长度
            int insertLength = text.length();
            
            // 重建原始行：删除插入的文本
            String beforeInsert = currentLine.substring(0, column - 1);
            String afterInsert = currentLine.substring(column - 1 + insertLength);
            String restoredLine = beforeInsert + afterInsert;
            
            // 设置回原始行
            editor.setLine(line, restoredLine);
        }
    }
    
    @Override
    public String getDescription() {
        return String.format("insert %d:%d \"%s\"", line, column, text);
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
    
    // Getter方法用于测试和调试
    public int getLine() {
        return line;
    }
    
    public int getColumn() {
        return column;
    }
    
    public String getText() {
        return text;
    }
    
    public String getOriginalLine() {
        return originalLine;
    }
}