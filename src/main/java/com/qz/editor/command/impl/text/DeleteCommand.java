package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;
import java.util.ArrayList;
import java.util.List;

/**
 * 删除文本命令
 */
public class DeleteCommand implements Command {
    
    private TextEditor editor;
    private int line;
    private int column;
    private int length;
    private List<String> originalDocument; // 保存整个文档状态用于撤销
    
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
        
        // 保存整个文档的原始状态用于撤销
        saveOriginalState();
        
        // 执行删除操作
        editor.delete(line, column, length);
    }
    
    private void saveOriginalState() {
        originalDocument = new ArrayList<>();
        for (int i = 1; i <= editor.getLineCount(); i++) {
            originalDocument.add(editor.getLine(i));
        }
    }
    
    @Override
    public void undo() {
        System.out.println("DEBUG: 开始撤销操作");
        System.out.println("DEBUG: originalDocument = " + originalDocument);
        
        if (editor == null || originalDocument == null) {
            System.out.println("DEBUG: 撤销条件不满足");
            return;
        }
        
        // 使用 setLines 恢复整个文档状态
        System.out.println("DEBUG: 调用 editor.setLines() 恢复文档");
        editor.setLines(new ArrayList<>(originalDocument));
        
        System.out.println("DEBUG: 撤销完成，检查第1行: " + editor.getLine(1));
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
        return length > 10;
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
    
    public List<String> getOriginalDocument() {
        return originalDocument;
    }
}