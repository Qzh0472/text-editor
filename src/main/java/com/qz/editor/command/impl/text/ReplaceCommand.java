package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;
import java.util.ArrayList;
import java.util.List;

/**
 * 替换文本命令
 * 等效于先执行delete，再执行insert
 */
public class ReplaceCommand implements Command {
    
    private TextEditor editor;
    private int line;
    private int column;
    private int length;
    private String newText;
    private List<String> originalDocument; // 保存整个文档状态用于撤销
    
    public ReplaceCommand(TextEditor editor, int line, int column, int length, String newText) {
        this.editor = editor;
        this.line = line;
        this.column = column;
        this.length = length;
        this.newText = newText;
    }
    
    @Override
    public void execute() {
        if (editor == null) {
            throw new IllegalStateException("编辑器未初始化");
        }
        if (length < 0) {
            throw new IllegalArgumentException("替换长度不能为负数");
        }
        if (newText == null) {
            newText = ""; // 允许用空字符串替换（相当于删除）
        }
        
        // 验证位置有效性
        if (!editor.isValidPosition(line, column)) {
            throw new IllegalArgumentException(
                String.format("替换位置无效: 行%d, 列%d", line, column));
        }
        
        // 检查替换范围是否越界（如果length > 0）
        if (length > 0) {
            String currentLine = editor.getLine(line);
            if (column - 1 + length > currentLine.length()) {
                throw new IllegalArgumentException(
                    String.format("替换长度超出行尾: 行%d, 位置%d, 长度%d, 行长度%d", 
                                line, column, length, currentLine.length()));
            }
        }
        
        // 保存整个文档的原始状态用于撤销
        saveOriginalState();
        
        // 执行替换操作
        editor.replace(line, column, length, newText);
    }
    
    private void saveOriginalState() {
        originalDocument = new ArrayList<>();
        for (int i = 1; i <= editor.getLineCount(); i++) {
            originalDocument.add(editor.getLine(i));
        }
    }
    
    @Override
    public void undo() {
        if (editor == null || originalDocument == null) return;
        
        // 直接恢复整个文档的原始状态
        editor.setLines(new ArrayList<>(originalDocument));
    }
    
    @Override
    public String getDescription() {
        if (length == 0) {
            return String.format("insert %d:%d \"%s\"", line, column, newText);
        } else if (newText.isEmpty()) {
            return String.format("delete %d:%d %d", line, column, length);
        } else {
            return String.format("replace %d:%d %d \"%s\"", line, column, length, newText);
        }
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
    
    @Override
    public boolean requiresConfirmation() {
        // 如果替换大量文本，建议确认
        return length > 10 || newText.length() > 20;
    }
    
    /**
     * 获取操作类型描述
     */
    public String getOperationType() {
        if (length == 0) {
            return "INSERT";
        } else if (newText.isEmpty()) {
            return "DELETE";
        } else {
            return "REPLACE";
        }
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
    
    public String getNewText() {
        return newText;
    }
    
    public List<String> getOriginalDocument() {
        return originalDocument;
    }
}
