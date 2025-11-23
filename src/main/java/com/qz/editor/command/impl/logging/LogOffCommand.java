package com.qz.editor.command.impl.logging;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 关闭日志命令
 */
public class LogOffCommand implements Command {
    private Workspace workspace;
    private String filePath; // 如果为null，关闭活动文件的日志
    private boolean wasEnabled; // 用于撤销
    
    public LogOffCommand(Workspace workspace) {
        this(workspace, null);
    }
    
    public LogOffCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        // 保存当前状态用于撤销
        String targetFile = filePath != null ? filePath : 
                           (workspace.getActiveEditor() != null ? workspace.getActiveEditor().getFilePath() : null);
        if (targetFile != null) {
            wasEnabled = workspace.isLoggingEnabledForFile(targetFile);
        }
        
        workspace.disableLogging(filePath);
    }
    
    @Override
    public void undo() {
        // 撤销禁用日志就是重新启用日志
        if (wasEnabled) {
            workspace.enableLogging(filePath);
        }
    }
    
    @Override
    public String getDescription() {
        return "log-off" + (filePath != null ? " " + filePath : "");
    }
    
    @Override
    public boolean isUndoable() {
        return wasEnabled;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public boolean wasEnabled() {
        return wasEnabled;
    }
}