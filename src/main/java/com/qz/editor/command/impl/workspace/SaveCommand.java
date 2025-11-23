package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

/**
 * 保存文件命令
 */
public class SaveCommand implements Command {
    private Workspace workspace;
    private String filePath; // 如果为null，保存活动文件
    
    public SaveCommand(Workspace workspace) {
        this(workspace, null);
    }
    
    public SaveCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        if (filePath == null) {
            workspace.saveFile(null); // 保存活动文件
        } else if ("all".equals(filePath)) {
            workspace.saveAllFiles(); // 保存所有文件
        } else {
            workspace.saveFile(filePath); // 保存指定文件
        }
    }
    
    @Override
    public void undo() {
        // 保存命令通常不支持撤销，因为文件已持久化
        System.out.println("保存操作无法撤销");
    }
    
    @Override
    public String getDescription() {
        if (filePath == null) {
            return "save";
        } else if ("all".equals(filePath)) {
            return "save all";
        } else {
            return "save " + filePath;
        }
    }
    
    @Override
    public boolean isUndoable() {
        return false; // 保存操作不支持撤销
    }
    
    public String getFilePath() {
        return filePath;
    }
}