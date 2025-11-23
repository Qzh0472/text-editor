package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 撤销命令
 */
public class UndoCommand implements Command {
    private Workspace workspace;
    private String undoneCommand; // 被撤销的命令描述
    
    public UndoCommand(Workspace workspace) {
        this.workspace = workspace;
    }
    
    @Override
    public void execute() {
        workspace.undo();
        // 注意：实际被撤销的命令信息需要在CommandExecutor中获取
    }
    
    @Override
    public void undo() {
        // 撤销的撤销就是重做
        workspace.redo();
    }
    
    @Override
    public String getDescription() {
        return "undo";
    }
    
    @Override
    public boolean isUndoable() {
        return true; // 撤销命令本身可以被撤销（通过重做）
    }
    
    public String getUndoneCommand() {
        return undoneCommand;
    }
}