package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 关闭文件命令
 */
public class CloseCommand implements Command {
    private Workspace workspace;
    private String filePath; // 如果为null，关闭活动文件
    
    public CloseCommand(Workspace workspace) {
        this(workspace, null);
    }
    
    public CloseCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        workspace.closeFile(filePath);
    }
    
    @Override
    public void undo() {
        // 关闭命令的撤销是重新加载文件
        // 注意：这里简化处理，实际应该保存文件状态
        if (filePath != null) {
            workspace.loadFile(filePath);
        } else {
            System.out.println("无法撤销关闭活动文件操作");
        }
    }
    
    @Override
    public String getDescription() {
        return "close" + (filePath != null ? " " + filePath : "");
    }
    
    @Override
    public boolean isUndoable() {
        return filePath != null; // 只有关闭指定文件才支持撤销
    }
    
    public String getFilePath() {
        return filePath;
    }
}