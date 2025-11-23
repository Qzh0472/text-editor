package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 切换活动文件命令
 */
public class EditCommand implements Command {
    private Workspace workspace;
    private String filePath;
    private String previousActiveFile; // 用于撤销
    
    public EditCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        // 保存当前活动文件用于撤销
        if (workspace.getActiveEditor() != null && workspace.getActiveEditor().getFilePath() != null) {
            previousActiveFile = workspace.getActiveEditor().getFilePath();
        }
        
        workspace.switchActiveEditor(filePath);
    }
    
    @Override
    public void undo() {
        // 切换回之前的活动文件
        if (previousActiveFile != null) {
            workspace.switchActiveEditor(previousActiveFile);
        }
    }
    
    @Override
    public String getDescription() {
        return "edit " + filePath;
    }
    
    @Override
    public boolean isUndoable() {
        return previousActiveFile != null;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public String getPreviousActiveFile() {
        return previousActiveFile;
    }
}