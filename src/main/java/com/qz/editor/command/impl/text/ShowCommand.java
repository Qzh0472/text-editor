package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;
import java.util.List;

/**
 * 显示文本命令（只读命令，不支持撤销）
 */
public class ShowCommand implements Command {
    
    private TextEditor editor;
    private int startLine;
    private int endLine;
    private List<String> result;
    
    public ShowCommand(TextEditor editor) {
        this(editor, -1, -1);
    }
    
    public ShowCommand(TextEditor editor, int startLine, int endLine) {
        this.editor = editor;
        this.startLine = startLine;
        this.endLine = endLine;
    }
    
    @Override
    public void execute() {
        if (editor == null) {
            throw new IllegalStateException("编辑器未初始化");
        }
        
        if (startLine == -1 && endLine == -1) {
            // 显示全部内容
            result = editor.show();
        } else {
            // 显示指定范围
            result = editor.show(startLine, endLine);
        }
        
        // 输出显示结果
        if (result != null) {
            for (String line : result) {
                System.out.println(line);
            }
        }
    }
    
    @Override
    public void undo() {
        // 显示命令不需要撤销
    }
    
    @Override
    public String getDescription() {
        if (startLine == -1 && endLine == -1) {
            return "show all";
        } else {
            return "show " + startLine + ":" + endLine;
        }
    }
    
    @Override
    public boolean isUndoable() {
        return false; // 显示命令不支持撤销
    }
    
    public List<String> getResult() {
        return result;
    }
}