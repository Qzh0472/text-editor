package com.qz.editor.workspace;

import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import com.qz.editor.model.WorkspaceMemento;
import com.qz.editor.observer.CommandEvent;
import com.qz.editor.observer.CommandListener;
import com.qz.editor.observer.EventPublisher;
import com.qz.editor.command.Command;
import com.qz.editor.command.CommandExecutor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作区核心类
 * 管理多个编辑器的状态，实现观察者模式和备忘录模式
 */
public class Workspace implements EventPublisher {
    
    private List<TextEditor> editors;
    private TextEditor activeEditor;
    private CommandExecutor commandExecutor;
    private List<CommandListener> listeners;
    private Map<String, Boolean> loggingStatus; // 文件日志状态
    private boolean globalLoggingEnabled;
    
    // 最近使用的文件列表（用于切换）
    private List<String> recentFiles;
    private static final int MAX_RECENT_FILES = 10;
    
    public Workspace() {
        this.editors = new ArrayList<>();
        this.listeners = new ArrayList<>();
        this.loggingStatus = new HashMap<>();
        this.recentFiles = new ArrayList<>();
        this.commandExecutor = new CommandExecutor();
        this.globalLoggingEnabled = false;
        
        // 工作区本身也作为事件发布者
        setupEventHandling();
    }
    
    /**
     * 设置事件处理
     */
    private void setupEventHandling() {
        // 可以在这里添加默认的事件监听器
    }
    
    /**
     * 加载文件到工作区
     * @param filePath 文件路径
     * @return 加载的编辑器
     */
    public TextEditor loadFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        
        // 检查文件是否已经打开
        for (TextEditor editor : editors) {
            if (filePath.equals(editor.getFilePath())) {
                // 文件已打开，切换到该文件
                switchActiveEditor(filePath);
                addToRecentFiles(filePath);
                return editor;
            }
        }
        
        // 创建新编辑器并加载文件
        TextEditor editor = new TextEditorImpl(filePath);
        editor.load(filePath);
        editors.add(editor);
        
        // 设置活动编辑器
        activeEditor = editor;
        
        // 检查是否需要自动启用日志
        checkAndEnableLogging(editor);
        
        // 添加到最近使用文件
        addToRecentFiles(filePath);
        
        // 发布文件加载事件
        notifyListeners(new CommandEvent(CommandEvent.EventType.AFTER_EXECUTE, 
                        "load " + filePath));
        
        System.out.println("已加载文件: " + filePath);
        return editor;
    }
    
    /**
     * 保存文件
     * @param filePath 文件路径，如果为null则保存活动文件
     */
    public void saveFile(String filePath) {
        if (activeEditor == null) {
            throw new IllegalStateException("没有活动文件可保存");
        }
        
        String savePath = filePath != null ? filePath : activeEditor.getFilePath();
        if (savePath == null) {
            throw new IllegalStateException("未指定保存路径");
        }
        
        activeEditor.save(savePath);
        
        // 发布文件保存事件
        notifyListeners(new CommandEvent(CommandEvent.EventType.AFTER_EXECUTE, 
                        "save " + savePath));
        
        System.out.println("已保存文件: " + savePath);
    }
    
    /**
     * 保存所有打开的文件
     */
    public void saveAllFiles() {
        if (editors.isEmpty()) {
            System.out.println("没有打开的文件可保存");
            return;
        }
        
        int savedCount = 0;
        for (TextEditor editor : editors) {
            if (editor.isModified() && editor.getFilePath() != null) {
                try {
                    editor.save(editor.getFilePath());
                    savedCount++;
                } catch (Exception e) {
                    System.err.println("保存文件失败: " + editor.getFilePath() + " - " + e.getMessage());
                }
            }
        }
        
        System.out.println("已保存 " + savedCount + " 个文件");
        notifyListeners(new CommandEvent(CommandEvent.EventType.AFTER_EXECUTE, "save all"));
    }
    
    /**
     * 关闭文件
     * @param filePath 文件路径，如果为null则关闭活动文件
     * @return 是否成功关闭
     */
    public boolean closeFile(String filePath) {
        TextEditor editorToClose;
        
        if (filePath == null) {
            editorToClose = activeEditor;
        } else {
            editorToClose = findEditorByPath(filePath);
        }
        
        if (editorToClose == null) {
            System.out.println("文件未打开: " + filePath);
            return false;
        }
        
        // 检查文件是否已修改
        if (editorToClose.isModified()) {
            System.out.println("文件已修改，是否保存? (y/n)");
            // 在实际应用中，这里应该等待用户输入
            // 暂时默认保存
            if (editorToClose.getFilePath() != null) {
                editorToClose.save(editorToClose.getFilePath());
            }
        }
        
        // 从最近文件列表中移除
        recentFiles.remove(editorToClose.getFilePath());
        
        // 移除编辑器
        editors.remove(editorToClose);
        
        // 更新活动编辑器
        if (editorToClose == activeEditor) {
            if (!editors.isEmpty()) {
                // 切换到最近使用的文件
                activeEditor = findMostRecentEditor();
            } else {
                activeEditor = null;
            }
        }
        
        // 发布文件关闭事件
        notifyListeners(new CommandEvent(CommandEvent.EventType.AFTER_EXECUTE, 
                        "close " + (filePath != null ? filePath : "active")));
        
        System.out.println("已关闭文件: " + editorToClose.getFilePath());
        return true;
    }
    
    /**
     * 切换活动文件
     * @param filePath 文件路径
     */
    public void switchActiveEditor(String filePath) {
        TextEditor editor = findEditorByPath(filePath);
        if (editor == null) {
            throw new IllegalArgumentException("文件未打开: " + filePath);
        }
        
        activeEditor = editor;
        addToRecentFiles(filePath);
        
        System.out.println("已切换到文件: " + filePath);
    }
    
    /**
     * 创建新文件
     * @param filePath 文件路径
     * @param withLog 是否启用日志
     * @return 创建的编辑器
     */
    public TextEditor createNewFile(String filePath, boolean withLog) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        
        // 检查文件是否已存在
        if (findEditorByPath(filePath) != null) {
            throw new IllegalArgumentException("文件已打开: " + filePath);
        }
        
        // 创建新编辑器
        TextEditor editor = new TextEditorImpl();
        editor.setFilePath(filePath);
        
        if (withLog) {
            // 添加日志标记
            editor.append("# log");
        }
        
        editor.setModified(true); // 新文件标记为已修改
        editors.add(editor);
        activeEditor = editor;
        
        // 如果要求启用日志，则设置日志状态
        if (withLog) {
            loggingStatus.put(filePath, true);
        }
        
        addToRecentFiles(filePath);
        
        System.out.println("已创建新文件: " + filePath + (withLog ? " (启用日志)" : ""));
        return editor;
    }
    
    /**
     * 获取文件列表信息
     * @return 文件列表信息字符串
     */
    public String getEditorList() {
        if (editors.isEmpty()) {
            return "没有打开的文件";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("打开的文件列表:\n");
        
        for (TextEditor editor : editors) {
            String filePath = editor.getFilePath() != null ? editor.getFilePath() : "未保存";
            String activeMarker = (editor == activeEditor) ? "* " : "  ";
            String modifiedMarker = editor.isModified() ? " [已修改]" : "";
            String loggingMarker = isLoggingEnabledForFile(editor.getFilePath()) ? " [日志]" : "";
            
            sb.append(activeMarker)
              .append(filePath)
              .append(modifiedMarker)
              .append(loggingMarker)
              .append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * 执行命令
     * @param command 要执行的命令
     */
    public void executeCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("命令不能为null");
        }
        
        commandExecutor.executeCommand(command);
    }
    
    /**
     * 撤销操作
     */
    public void undo() {
        commandExecutor.undo();
    }
    
    /**
     * 重做操作
     */
    public void redo() {
        commandExecutor.redo();
    }
    
    /**
     * 启用文件日志
     * @param filePath 文件路径，如果为null则启用活动文件
     */
    public void enableLogging(String filePath) {
        String targetFile = filePath != null ? filePath : 
                           (activeEditor != null ? activeEditor.getFilePath() : null);
        
        if (targetFile == null) {
            throw new IllegalStateException("未指定文件路径且没有活动文件");
        }
        
        loggingStatus.put(targetFile, true);
        System.out.println("已启用日志记录: " + targetFile);
    }
    
    /**
     * 禁用文件日志
     * @param filePath 文件路径，如果为null则禁用活动文件
     */
    public void disableLogging(String filePath) {
        String targetFile = filePath != null ? filePath : 
                           (activeEditor != null ? activeEditor.getFilePath() : null);
        
        if (targetFile == null) {
            throw new IllegalStateException("未指定文件路径且没有活动文件");
        }
        
        loggingStatus.put(targetFile, false);
        System.out.println("已禁用日志记录: " + targetFile);
    }
    
    /**
     * 检查文件是否启用日志
     * @param filePath 文件路径
     * @return 是否启用日志
     */
    public boolean isLoggingEnabledForFile(String filePath) {
        return loggingStatus.getOrDefault(filePath, false);
    }
    
    // ========== 辅助方法 ==========
    
    private TextEditor findEditorByPath(String filePath) {
        for (TextEditor editor : editors) {
            if (filePath.equals(editor.getFilePath())) {
                return editor;
            }
        }
        return null;
    }
    
    private TextEditor findMostRecentEditor() {
        for (String recentFile : recentFiles) {
            TextEditor editor = findEditorByPath(recentFile);
            if (editor != null) {
                return editor;
            }
        }
        return editors.isEmpty() ? null : editors.get(0);
    }
    
    private void addToRecentFiles(String filePath) {
        recentFiles.remove(filePath);
        recentFiles.add(0, filePath); // 添加到开头
        
        // 限制最近文件数量
        if (recentFiles.size() > MAX_RECENT_FILES) {
            recentFiles = recentFiles.subList(0, MAX_RECENT_FILES);
        }
    }
    
    private void checkAndEnableLogging(TextEditor editor) {
        if (editor.getFilePath() != null && !editor.getLines().isEmpty()) {
            String firstLine = editor.getLines().get(0);
            if ("# log".equals(firstLine.trim())) {
                loggingStatus.put(editor.getFilePath(), true);
                System.out.println("检测到日志标记，已自动启用日志: " + editor.getFilePath());
            }
        }
    }
    
    // ========== Getter方法 ==========
    
    public List<TextEditor> getEditors() {
        return new ArrayList<>(editors);
    }
    
    public TextEditor getActiveEditor() {
        return activeEditor;
    }
    
    public CommandExecutor getCommandExecutor() {
        return commandExecutor;
    }
    
    public List<String> getRecentFiles() {
        return new ArrayList<>(recentFiles);
    }
    
    public boolean isGlobalLoggingEnabled() {
        return globalLoggingEnabled;
    }
    
    public void setGlobalLoggingEnabled(boolean enabled) {
        this.globalLoggingEnabled = enabled;
    }
    
    // ========== 观察者模式实现 ==========
    
    @Override
    public void addListener(CommandListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    @Override
    public void removeListener(CommandListener listener) {
        listeners.remove(listener);
    }
    
    @Override
    public void notifyListeners(CommandEvent event) {
        if (!globalLoggingEnabled) return;
        
        for (CommandListener listener : listeners) {
            try {
                listener.onCommandEvent(event);
            } catch (Exception e) {
                System.err.println("监听器执行失败: " + e.getMessage());
            }
        }
    }
    
    // ========== 状态信息 ==========
    
    public String getStatus() {
        return String.format("工作区状态: 打开文件%d个, 活动文件: %s, 监听器%d个", 
                           editors.size(),
                           activeEditor != null ? 
                               (activeEditor.getFilePath() != null ? 
                                activeEditor.getFilePath() : "未保存") : "无",
                           listeners.size());
    }
    
    @Override
    public String toString() {
        return "Workspace{editors=" + editors.size() + 
               ", active=" + (activeEditor != null) + 
               ", listeners=" + listeners.size() + "}";
    }

        // ========== 备忘录模式方法 ==========

    /**
     * 保存工作区状态到备忘录
     * @return 工作区状态备忘录
     */
    public WorkspaceMemento saveToMemento() {
        WorkspaceMemento memento = new WorkspaceMemento();
        
        // 保存打开的文件列表
        List<String> openFiles = new ArrayList<>();
        for (TextEditor editor : editors) {
            if (editor.getFilePath() != null) {
                openFiles.add(editor.getFilePath());
            }
        }
        memento.setOpenFiles(openFiles);
        
        // 保存活动文件
        if (activeEditor != null && activeEditor.getFilePath() != null) {
            memento.setActiveFile(activeEditor.getFilePath());
        }
        
        // 保存修改状态
        Map<String, Boolean> modifiedStatus = new HashMap<>();
        for (TextEditor editor : editors) {
            if (editor.getFilePath() != null) {
                modifiedStatus.put(editor.getFilePath(), editor.isModified());
            }
        }
        memento.setModifiedStatus(modifiedStatus);
        
        // 保存日志状态
        memento.setLoggingStatus(new HashMap<>(loggingStatus));
        
        // 保存最近文件列表
        memento.setRecentFiles(new ArrayList<>(recentFiles));
        
        return memento;
    }

    /**
     * 从备忘录恢复工作区状态
     * @param memento 工作区状态备忘录
     */
    public void restoreFromMemento(WorkspaceMemento memento) {
        if (memento == null) {
            return;
        }
        
        // 清空当前工作区
        editors.clear();
        loggingStatus.clear();
        recentFiles.clear();
        
        // 恢复打开的文件
        for (String filePath : memento.getOpenFiles()) {
            try {
                TextEditor editor = loadFile(filePath);
                
                // 恢复修改状态
                if (memento.getModifiedStatus().containsKey(filePath)) {
                    editor.setModified(memento.getModifiedStatus().get(filePath));
                }
                
            } catch (Exception e) {
                System.err.println("恢复文件失败: " + filePath + " - " + e.getMessage());
            }
        }
        
        // 恢复活动文件
        if (memento.getActiveFile() != null) {
            switchActiveEditor(memento.getActiveFile());
        }
        
        // 恢复日志状态
        loggingStatus.putAll(memento.getLoggingStatus());
        
        // 恢复最近文件列表
        recentFiles.addAll(memento.getRecentFiles());
        
        System.out.println("工作区状态已恢复");
    }
}