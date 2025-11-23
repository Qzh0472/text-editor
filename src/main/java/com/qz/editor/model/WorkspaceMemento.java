package com.qz.editor.model;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class WorkspaceMemento {
    private List<String> openFiles;
    private String activeFile;
    private Map<String, Boolean> modifiedStatus;
    private Map<String, Boolean> loggingStatus;
    private List<String> recentFiles;
    
    public WorkspaceMemento() {
        this.openFiles = new ArrayList<>();
        this.modifiedStatus = new HashMap<>();
        this.loggingStatus = new HashMap<>();
        this.recentFiles = new ArrayList<>();
    }
    
    // Getter和Setter方法
    public List<String> getOpenFiles() { return openFiles; }
    public void setOpenFiles(List<String> openFiles) { this.openFiles = openFiles; }
    
    public String getActiveFile() { return activeFile; }
    public void setActiveFile(String activeFile) { this.activeFile = activeFile; }
    
    public Map<String, Boolean> getModifiedStatus() { return modifiedStatus; }
    public void setModifiedStatus(Map<String, Boolean> modifiedStatus) { this.modifiedStatus = modifiedStatus; }
    
    public Map<String, Boolean> getLoggingStatus() { return loggingStatus; }
    public void setLoggingStatus(Map<String, Boolean> loggingStatus) { this.loggingStatus = loggingStatus; }
    
    public List<String> getRecentFiles() { return recentFiles; }
    public void setRecentFiles(List<String> recentFiles) { this.recentFiles = recentFiles; }
    
    public void saveToFile(String filePath) {
        // 简化实现 - 在实际应用中应该序列化到文件
        System.out.println("工作区状态保存到: " + filePath);
    }
    
    public static WorkspaceMemento loadFromFile(String filePath) {
        // 简化实现 - 在实际应用中应该从文件反序列化
        System.out.println("从文件加载工作区状态: " + filePath);
        return new WorkspaceMemento();
    }
}