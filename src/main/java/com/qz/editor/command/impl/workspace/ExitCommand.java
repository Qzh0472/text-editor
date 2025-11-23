package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.WorkspaceManager;

/**
 * 退出程序命令
 */
public class ExitCommand implements Command {
    private WorkspaceManager workspaceManager;
    private boolean confirmed;
    
    public ExitCommand(WorkspaceManager workspaceManager) {
        this.workspaceManager = workspaceManager;
        this.confirmed = false;
    }
    
    @Override
    public void execute() {
        // 检查是否有未保存的文件
        boolean hasUnsavedChanges = false;
        for (var editor : workspaceManager.getWorkspace().getEditors()) {
            if (editor.isModified()) {
                hasUnsavedChanges = true;
                break;
            }
        }
        
        if (hasUnsavedChanges && !confirmed) {
            System.out.println("有未保存的文件，确定要退出吗? (y/n)");
            // 在实际应用中，这里应该等待用户输入
            // 暂时默认确认退出
            confirmed = true;
        }
        
        if (confirmed || !hasUnsavedChanges) {
            workspaceManager.exit();
            System.out.println("程序退出");
            System.exit(0);
        }
    }
    
    @Override
    public void undo() {
        // 退出命令不支持撤销
        System.out.println("退出操作无法撤销");
    }
    
    @Override
    public String getDescription() {
        return "exit";
    }
    
    @Override
    public boolean isUndoable() {
        return false;
    }
    
    @Override
    public boolean requiresConfirmation() {
        return true; // 退出命令需要确认
    }
    
    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }
}