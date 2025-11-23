package com.qz.editor.command.impl.logging;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 启用日志命令
 */
public class LogOnCommand implements Command {
    private Workspace workspace;
    private String filePath; // 如果为null，启用活动文件的日志
    
    public LogOnCommand(Workspace workspace) {
        this(workspace, null);
    }
    
    public LogOnCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        workspace.enableLogging(filePath);
        
        // 如果工作区有全局日志设置，也启用
        workspace.setGlobalLoggingEnabled(true);
    }
    
    @Override
    public void undo() {
        // 撤销启用日志就是禁用日志
        workspace.disableLogging(filePath);
    }
    
    @Override
    public String getDescription() {
        return "log-on" + (filePath != null ? " " + filePath : "");
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
    
    public String getFilePath() {
        return filePath;
    }
}