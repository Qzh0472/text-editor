package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;
import java.util.ArrayList;
import java.util.List;

/**
 * 插入文本命令
 */
public class InsertCommand implements Command {
    
    private TextEditor editor;
    private int line;
    private int column;
    private String text;
    private List<String> originalDocument; // 保存整个文档状态用于撤销
    private int originalLineCount;
    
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
        
        // 保存整个文档的原始状态用于撤销
        saveOriginalState();
        
        // 执行插入操作
        editor.insert(line, column, text);
    }
    
    private void saveOriginalState() {
        originalLineCount = editor.getLineCount();
        originalDocument = new ArrayList<>();
        for (int i = 1; i <= originalLineCount; i++) {
            originalDocument.add(editor.getLine(i));
        }
    }
    
    private void restoreOriginalState() {
        // 通过设置行来恢复原始状态
        editor.setLines(new ArrayList<>(originalDocument));
    }
    
    @Override
    public void undo() {
        if (editor == null || originalDocument == null) return;
        
        // 直接恢复整个文档的原始状态
        restoreOriginalState();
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
    
    public List<String> getOriginalDocument() {
        return originalDocument;
    }
}