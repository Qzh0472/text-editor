package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;

/**
 * 删除文本命令
 */
public class DeleteCommand implements Command {
    
    private TextEditor editor;
    private int line;
    private int column;
    private int length;
    private String deletedText; // 用于撤销操作
    private String originalLine; // 原始行内容
    
    public DeleteCommand(TextEditor editor, int line, int column, int length) {
        this.editor = editor;
        this.line = line;
        this.column = column;
        this.length = length;
    }
    
    @Override
    public void execute() {
        if (editor == null) {
            throw new IllegalStateException("编辑器未初始化");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("删除长度必须大于0");
        }
        
        // 验证位置有效性
        if (!editor.isValidPosition(line, column)) {
            throw new IllegalArgumentException(
                String.format("删除位置无效: 行%d, 列%d", line, column));
        }
        
        // 检查删除范围是否越界
        String currentLine = editor.getLine(line);
        if (column - 1 + length > currentLine.length()) {
            throw new IllegalArgumentException(
                String.format("删除长度超出行尾: 行%d, 位置%d, 长度%d, 行长度%d", 
                            line, column, length, currentLine.length()));
        }
        
        // 保存原始行内容和被删除的文本
        originalLine = currentLine;
        deletedText = currentLine.substring(column - 1, column - 1 + length);
        
        // 执行删除操作
        editor.delete(line, column, length);
    }
    
    @Override
    public void undo() {
        if (editor == null || deletedText == null || originalLine == null) return;
        
        // 恢复被删除的文本
        if (line >= 1 && line <= editor.getLineCount()) {
            // 获取当前行（删除后的行）
            String currentLine = editor.getLine(line);
            
            // 重建原始行：在删除位置插入被删除的文本
            String beforeDelete = currentLine.substring(0, column - 1);
            String afterDelete = currentLine.substring(column - 1);
            String restoredLine = beforeDelete + deletedText + afterDelete;
            
            // 设置回原始行
            editor.setLine(line, restoredLine);
        }
    }
    
    @Override
    public String getDescription() {
        return String.format("delete %d:%d %d", line, column, length);
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
    
    @Override
    public boolean requiresConfirmation() {
        // 删除操作可能需要确认，特别是删除大量文本时
        return length > 10; // 如果删除长度超过10个字符，建议确认
    }
    
    // Getter方法用于测试和调试
    public int getLine() {
        return line;
    }
    
    public int getColumn() {
        return column;
    }
    
    public int getLength() {
        return length;
    }
    
    public String getDeletedText() {
        return deletedText;
    }
    
    public String getOriginalLine() {
        return originalLine;
    }
}