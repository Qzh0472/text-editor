package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;

public class LoadCommand implements Command {
    private Workspace workspace;
    private String filePath;
    
    public LoadCommand(Workspace workspace, String filePath) {
        this.workspace = workspace;
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        workspace.loadFile(filePath);
    }
    
    @Override
    public void undo() {
        // 加载命令通常不支持撤销，或者可以关闭文件
        workspace.closeFile(filePath);
    }
    
    @Override
    public String getDescription() {
        return "load " + filePath;
    }
    
    @Override
    public boolean isUndoable() {
        return true; // 可以通过关闭文件来撤销
    }
}