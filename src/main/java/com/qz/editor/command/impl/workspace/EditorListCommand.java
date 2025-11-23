package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 显示文件列表命令
 */
public class EditorListCommand implements Command {
    private Workspace workspace;
    private String listOutput; // 用于测试
    
    public EditorListCommand(Workspace workspace) {
        this.workspace = workspace;
    }
    
    @Override
    public void execute() {
        listOutput = workspace.getEditorList();
        System.out.println(listOutput);
    }
    
    @Override
    public void undo() {
        // 显示命令不需要撤销
    }
    
    @Override
    public String getDescription() {
        return "editor-list";
    }
    
    @Override
    public boolean isUndoable() {
        return false;
    }
    
    public String getListOutput() {
        return listOutput;
    }
}