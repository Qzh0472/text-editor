package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 重做命令
 */
public class RedoCommand implements Command {
    private Workspace workspace;
    private String redoneCommand; // 被重做的命令描述
    
    public RedoCommand(Workspace workspace) {
        this.workspace = workspace;
    }
    
    @Override
    public void execute() {
        workspace.redo();
    }
    
    @Override
    public void undo() {
        // 重做的撤销就是撤销
        workspace.undo();
    }
    
    @Override
    public String getDescription() {
        return "redo";
    }
    
    @Override
    public boolean isUndoable() {
        return true; // 重做命令本身可以被撤销（通过撤销）
    }
    
    public String getRedoneCommand() {
        return redoneCommand;
    }
}