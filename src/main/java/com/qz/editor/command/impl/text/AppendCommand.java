package com.qz.editor.command.impl.text;

import com.qz.editor.command.Command;
import com.qz.editor.editor.TextEditor;

/**
 * 追加文本命令
 */
public class AppendCommand implements Command {
    
    private TextEditor editor;
    private String text;
    
    public AppendCommand(TextEditor editor, String text) {
        this.editor = editor;
        this.text = text;
    }
    
    @Override
    public void execute() {
        if (editor == null) {
            throw new IllegalStateException("编辑器未初始化");
        }
        if (text == null) {
            throw new IllegalArgumentException("追加文本不能为null");
        }
        editor.append(text);
    }
    
    @Override
    public void undo() {
        if (editor == null) return;
        
        // 删除最后一行（即刚刚追加的行）
        var lines = editor.getLines();
        if (!lines.isEmpty()) {
            lines.remove(lines.size() - 1);
            editor.setLines(lines);
        }
    }
    
    @Override
    public String getDescription() {
        return "append \"" + text + "\"";
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
}