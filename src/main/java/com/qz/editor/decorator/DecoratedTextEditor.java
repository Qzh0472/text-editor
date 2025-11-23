package com.qz.editor.decorator;

import com.qz.editor.editor.TextEditor;
import com.qz.editor.command.Command;

import java.util.List;

/**
 * 装饰的文本编辑器
 * 使用装饰器模式增强文本显示功能
 */
public class DecoratedTextEditor implements TextEditor {
    
    private TextEditor baseEditor;
    private TextDisplayDecorator displayDecorator;
    
    public DecoratedTextEditor(TextEditor baseEditor) {
        this.baseEditor = baseEditor;
        this.displayDecorator = null;
    }
    
    public DecoratedTextEditor(TextEditor baseEditor, TextDisplayDecorator displayDecorator) {
        this.baseEditor = baseEditor;
        this.displayDecorator = displayDecorator;
    }
    
    @Override
    public List<String> show(int startLine, int endLine) {
        List<String> originalLines = baseEditor.show(startLine, endLine);
        if (displayDecorator != null) {
            return displayDecorator.decorateAllLines(originalLines);
        }
        return originalLines;
    }
    
    // 以下方法直接委托给基础编辑器
    
    @Override
    public void load(String filePath) {
        baseEditor.load(filePath);
    }
    
    @Override
    public void save(String filePath) {
        baseEditor.save(filePath);
    }
    
    @Override
    public List<String> getLines() {
        return baseEditor.getLines();
    }
    
    @Override
    public void setLines(List<String> lines) {
        baseEditor.setLines(lines);
    }
    
    @Override
    public boolean isModified() {
        return baseEditor.isModified();
    }
    
    @Override
    public void setModified(boolean modified) {
        baseEditor.setModified(modified);
    }
    
    @Override
    public String getFilePath() {
        return baseEditor.getFilePath();
    }
    
    @Override
    public void setFilePath(String filePath) {
        baseEditor.setFilePath(filePath);
    }
    
    @Override
    public boolean canUndo() {
        return baseEditor.canUndo();
    }
    
    @Override
    public boolean canRedo() {
        return baseEditor.canRedo();
    }
    
    @Override
    public void append(String text) {
        baseEditor.append(text);
    }
    
    @Override
    public void insert(int line, int col, String text) {
        baseEditor.insert(line, col, text);
    }
    
    @Override
    public void delete(int line, int col, int length) {
        baseEditor.delete(line, col, length);
    }
    
    @Override
    public void replace(int line, int col, int length, String text) {
        baseEditor.replace(line, col, length, text);
    }
    
    @Override
    public void executeCommand(Command command) {
        baseEditor.executeCommand(command);
    }
    
    @Override
    public void undo() {
        baseEditor.undo();
    }
    
    @Override
    public void redo() {
        baseEditor.redo();
    }
    
    // 装饰器相关方法
    
    public TextDisplayDecorator getDisplayDecorator() {
        return displayDecorator;
    }
    
    public void setDisplayDecorator(TextDisplayDecorator displayDecorator) {
        this.displayDecorator = displayDecorator;
    }
    
    public void addDecorator(TextDisplayDecorator decorator) {
        if (this.displayDecorator == null) {
            this.displayDecorator = decorator;
        } else if (decorator instanceof BorderDecorator) {
            // 如果是边框装饰器，放在最外层，使用公共方法设置内部装饰器
            BorderDecorator borderDecorator = (BorderDecorator) decorator;
            borderDecorator.setDecorator(this.displayDecorator);
            this.displayDecorator = borderDecorator;
        } else {
            // 其他装饰器放在内层
            this.displayDecorator = decorator;
        }
    }
    
    public void clearDecorators() {
        this.displayDecorator = null;
    }
    
    @Override
    public String toString() {
        return "DecoratedTextEditor{" +
               "baseEditor=" + baseEditor +
               ", decorator=" + (displayDecorator != null ? displayDecorator.getDescription() : "无") +
               '}';
    }
}