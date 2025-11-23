package com.qz.editor.workspace;

import com.qz.editor.model.WorkspaceMemento;
import com.qz.editor.observer.CommandListener;
import com.qz.editor.observer.CommandEvent;
import com.qz.editor.logging.FileLogger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作区管理器
 * 负责工作区的持久化、会话管理和高级功能
 */
public class WorkspaceManager {
    
    private Workspace workspace;
    private String sessionId;
    private LocalDateTime sessionStartTime;
    private List<FileLogger> loggers;
    private boolean autoSaveEnabled;
    private int autoSaveInterval; // 自动保存间隔（分钟）
    
    // 配置文件路径
    private static final String WORKSPACE_CONFIG_FILE = ".editor_workspace";
    private static final String SESSION_LOG_DIR = "sessions";
    
    public WorkspaceManager() {
        this.workspace = new Workspace();
        this.sessionId = generateSessionId();
        this.sessionStartTime = LocalDateTime.now();
        this.loggers = new ArrayList<>();
        this.autoSaveEnabled = true;
        this.autoSaveInterval = 5; // 默认5分钟
        
        setupSessionLogging();
        loadWorkspaceState();
    }
    
    public WorkspaceManager(Workspace workspace) {
        this.workspace = workspace;
        this.sessionId = generateSessionId();
        this.sessionStartTime = LocalDateTime.now();
        this.loggers = new ArrayList<>();
        this.autoSaveEnabled = true;
        this.autoSaveInterval = 5;
        
        setupSessionLogging();
        loadWorkspaceState();
    }
    
    /**
     * 设置会话日志
     */
    private void setupSessionLogging() {
        // 创建会话目录
        try {
            Files.createDirectories(Paths.get(SESSION_LOG_DIR));
        } catch (IOException e) {
            System.err.println("创建会话目录失败: " + e.getMessage());
        }
        
        // 记录会话开始
        System.out.println("会话开始: " + sessionId);
        System.out.println("开始时间: " + sessionStartTime.format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
    
    /**
     * 生成会话ID
     */
    private String generateSessionId() {
        return "session_" + System.currentTimeMillis();
    }
    
    /**
     * 加载工作区状态
     */
    private void loadWorkspaceState() {
        try {
            WorkspaceMemento memento = WorkspaceMemento.loadFromFile(WORKSPACE_CONFIG_FILE);
            if (memento != null) {
                workspace.restoreFromMemento(memento);
                System.out.println("已恢复工作区状态");
            }
        } catch (Exception e) {
            System.out.println("无法恢复工作区状态，创建新工作区: " + e.getMessage());
        }
    }
    
    /**
     * 保存工作区状态
     */
    public void saveWorkspaceState() {
        try {
            WorkspaceMemento memento = workspace.saveToMemento();
            memento.saveToFile(WORKSPACE_CONFIG_FILE);
            System.out.println("工作区状态已保存");
        } catch (Exception e) {
            System.err.println("保存工作区状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 自动保存工作区
     */
    public void autoSave() {
        if (autoSaveEnabled) {
            saveWorkspaceState();
            System.out.println("自动保存完成: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
    }
    
    /**
     * 创建会话报告
     */
    public String createSessionReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== 编辑会话报告 ===\n");
        report.append("会话ID: ").append(sessionId).append("\n");
        report.append("开始时间: ").append(sessionStartTime.format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        report.append("持续时间: ").append(getSessionDuration()).append("\n");
        report.append("\n");
        
        report.append(workspace.getStatus()).append("\n");
        report.append("\n");
        
        report.append("最近文件:\n");
        List<String> recentFiles = workspace.getRecentFiles();
        if (recentFiles.isEmpty()) {
            report.append("  无最近文件\n");
        } else {
            for (int i = 0; i < recentFiles.size(); i++) {
                report.append("  ").append(i + 1).append(". ").append(recentFiles.get(i)).append("\n");
            }
        }
        
        return report.toString();
    }
    
    /**
     * 获取会话持续时间
     */
    public String getSessionDuration() {
        LocalDateTime now = LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(sessionStartTime, now);
        
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
    
    /**
     * 导出工作区状态
     */
    public void exportWorkspace(String filePath) {
        try {
            WorkspaceMemento memento = workspace.saveToMemento();
            memento.saveToFile(filePath);
            System.out.println("工作区已导出到: " + filePath);
        } catch (Exception e) {
            System.err.println("导出工作区失败: " + e.getMessage());
        }
    }
    
    /**
     * 导入工作区状态
     */
    public void importWorkspace(String filePath) {
        try {
            WorkspaceMemento memento = WorkspaceMemento.loadFromFile(filePath);
            workspace.restoreFromMemento(memento);
            System.out.println("工作区已从文件导入: " + filePath);
        } catch (Exception e) {
            System.err.println("导入工作区失败: " + e.getMessage());
        }
    }
    
    /**
     * 清理工作区
     */
    public void cleanupWorkspace() {
        // 关闭所有未修改的文件
        List<com.qz.editor.editor.TextEditor> editorsToClose = new ArrayList<>();
        for (com.qz.editor.editor.TextEditor editor : workspace.getEditors()) {
            if (!editor.isModified()) {
                editorsToClose.add(editor);
            }
        }
        
        for (com.qz.editor.editor.TextEditor editor : editorsToClose) {
            workspace.closeFile(editor.getFilePath());
        }
        
        System.out.println("已清理 " + editorsToClose.size() + " 个未修改的文件");
    }
    
    /**
     * 备份工作区
     */
    public void backupWorkspace() {
        String backupFile = WORKSPACE_CONFIG_FILE + ".backup." + 
                           LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        try {
            WorkspaceMemento memento = workspace.saveToMemento();
            memento.saveToFile(backupFile);
            System.out.println("工作区已备份到: " + backupFile);
        } catch (Exception e) {
            System.err.println("备份工作区失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加文件日志器
     */
    public void addFileLogger(String filePath) {
        try {
            FileLogger logger = new FileLogger(filePath);
            loggers.add(logger);
            
            // 添加为工作区监听器
            workspace.addListener(new CommandListener() {
                @Override
                public void onCommandEvent(CommandEvent event) {
                    if (workspace.isLoggingEnabledForFile(filePath)) {
                        logger.log("COMMAND", event.getDescription());
                    }
                }
            });
            
            System.out.println("已为文件添加日志器: " + filePath);
        } catch (Exception e) {
            System.err.println("添加文件日志器失败: " + e.getMessage());
        }
    }
    
    /**
     * 显示工作区统计信息
     */
    public String getWorkspaceStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("=== 工作区统计 ===\n");
        stats.append("会话信息:\n");
        stats.append("  会话ID: ").append(sessionId).append("\n");
        stats.append("  开始时间: ").append(sessionStartTime.format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        stats.append("  持续时间: ").append(getSessionDuration()).append("\n");
        stats.append("\n");
        
        stats.append("文件统计:\n");
        stats.append("  打开文件数: ").append(workspace.getEditors().size()).append("\n");
        stats.append("  最近文件数: ").append(workspace.getRecentFiles().size()).append("\n");
        stats.append("  启用日志的文件数: ").append(getLoggingFileCount()).append("\n");
        stats.append("\n");
        
        stats.append("命令统计:\n");
        stats.append("  可撤销命令: ").append(workspace.getCommandExecutor().getUndoCount()).append("\n");
        stats.append("  可重做命令: ").append(workspace.getCommandExecutor().getRedoCount()).append("\n");
        stats.append("  监听器数量: ").append(getListenerCount()).append("\n");
        
        return stats.toString();
    }
    
    /**
     * 获取启用日志的文件数量
     */
    private int getLoggingFileCount() {
        int count = 0;
        for (com.qz.editor.editor.TextEditor editor : workspace.getEditors()) {
            if (workspace.isLoggingEnabledForFile(editor.getFilePath())) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * 获取监听器数量（需要通过反射或其他方式获取，这里简化处理）
     */
    private int getListenerCount() {
        // 在实际实现中，可能需要通过反射获取工作区的监听器数量
        // 这里返回一个估计值
        return loggers.size() + 1; // +1 表示工作区自身的监听器
    }
    
    /**
     * 退出工作区（清理资源）
     */
    public void exit() {
        System.out.println("正在退出工作区...");
        
        // 保存工作区状态
        if (autoSaveEnabled) {
            saveWorkspaceState();
        }
        
        // 关闭所有日志器
        for (FileLogger logger : loggers) {
            try {
                // 如果有关闭方法，调用它
                System.out.println("关闭日志器: " + logger.toString());
            } catch (Exception e) {
                System.err.println("关闭日志器失败: " + e.getMessage());
            }
        }
        
        // 生成会话报告
        System.out.println("\n" + createSessionReport());
        
        System.out.println("工作区退出完成");
    }
    
    // ========== Getter和Setter方法 ==========
    
    public Workspace getWorkspace() {
        return workspace;
    }
    
    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public LocalDateTime getSessionStartTime() {
        return sessionStartTime;
    }
    
    public boolean isAutoSaveEnabled() {
        return autoSaveEnabled;
    }
    
    public void setAutoSaveEnabled(boolean autoSaveEnabled) {
        this.autoSaveEnabled = autoSaveEnabled;
        System.out.println("自动保存: " + (autoSaveEnabled ? "启用" : "禁用"));
    }
    
    public int getAutoSaveInterval() {
        return autoSaveInterval;
    }
    
    public void setAutoSaveInterval(int autoSaveInterval) {
        if (autoSaveInterval < 1) {
            throw new IllegalArgumentException("自动保存间隔必须大于0");
        }
        this.autoSaveInterval = autoSaveInterval;
        System.out.println("自动保存间隔设置为: " + autoSaveInterval + " 分钟");
    }
    
    public List<FileLogger> getLoggers() {
        return new ArrayList<>(loggers);
    }
    
    @Override
    public String toString() {
        return "WorkspaceManager{" +
               "sessionId='" + sessionId + '\'' +
               ", autoSave=" + autoSaveEnabled +
               ", interval=" + autoSaveInterval + "min" +
               ", loggers=" + loggers.size() +
               '}';
    }
}