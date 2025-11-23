package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 创建新缓冲区命令
 */
public class InitCommand implements Command {
    private Workspace workspace;
    private String filePath;
    private boolean withLog;
    
    public InitCommand(Workspace workspace, String filePath) {
        this(workspace, filePath, false);
    }
    
    public InitCommand(Workspace workspace, String filePath, boolean withLog) {
        this.workspace = workspace;
        this.filePath = filePath;
        this.withLog = withLog;
    }
    
    @Override
    public void execute() {
        workspace.createNewFile(filePath, withLog);
    }
    
    @Override
    public void undo() {
        // 通过关闭文件来撤销创建
        workspace.closeFile(filePath);
    }
    
    @Override
    public String getDescription() {
        return "init " + filePath + (withLog ? " with-log" : "");
    }
    
    @Override
    public boolean isUndoable() {
        return true;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public boolean isWithLog() {
        return withLog;
    }
}