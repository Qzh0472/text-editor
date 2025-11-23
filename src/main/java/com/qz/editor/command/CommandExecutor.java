package com.qz.editor.command;

import com.qz.editor.observer.CommandEvent;
import com.qz.editor.observer.CommandListener;
import com.qz.editor.observer.EventPublisher;

import java.util.ArrayList;
import java.util.List;

/**
 * 命令执行器（简化版）
 */
public class CommandExecutor implements EventPublisher {
    
    private CommandHistory commandHistory;
    private List<CommandListener> listeners;
    private boolean loggingEnabled;
    
    public CommandExecutor() {
        this.commandHistory = new CommandHistory();
        this.listeners = new ArrayList<>();
        this.loggingEnabled = true;
    }
    
    public CommandExecutor(int maxHistorySize) {
        this.commandHistory = new CommandHistory(maxHistorySize);
        this.listeners = new ArrayList<>();
        this.loggingEnabled = true;
    }
    
    public boolean executeCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("命令不能为null");
        }
        
        try {
            // 发送执行前事件
            notifyListeners(new CommandEvent(CommandEvent.EventType.BEFORE_EXECUTE, command.getDescription()));
            
            // 执行命令
            commandHistory.executeCommand(command);
            
            // 发送执行后事件
            notifyListeners(new CommandEvent(CommandEvent.EventType.AFTER_EXECUTE, command.getDescription()));
            
            System.out.println("执行命令: " + command.getDescription());
            return true;
            
        } catch (Exception e) {
            System.err.println("命令执行失败: " + command.getDescription());
            System.err.println("错误信息: " + e.getMessage());
            
            // 发送执行失败事件
            notifyListeners(new CommandEvent(CommandEvent.EventType.EXECUTE_FAILED, command.getDescription(), e.getMessage()));
            return false;
        }
    }
    
    public Command undo() {
        if (!canUndo()) {
            System.out.println("没有可撤销的命令");
            return null;
        }
        
        try {
            Command command = commandHistory.undo();
            notifyListeners(new CommandEvent(CommandEvent.EventType.UNDO, command.getDescription()));
            System.out.println("撤销命令: " + command.getDescription());
            return command;
        } catch (Exception e) {
            System.err.println("撤销命令失败: " + e.getMessage());
            notifyListeners(new CommandEvent(CommandEvent.EventType.UNDO_FAILED, null, e.getMessage()));
            return null;
        }
    }
    
    public Command redo() {
        if (!canRedo()) {
            System.out.println("没有可重做的命令");
            return null;
        }
        
        try {
            Command command = commandHistory.redo();
            notifyListeners(new CommandEvent(CommandEvent.EventType.REDO, command.getDescription()));
            System.out.println("重做命令: " + command.getDescription());
            return command;
        } catch (Exception e) {
            System.err.println("重做命令失败: " + e.getMessage());
            notifyListeners(new CommandEvent(CommandEvent.EventType.REDO_FAILED, null, e.getMessage()));
            return null;
        }
    }
    
    public boolean canUndo() { return commandHistory.canUndo(); }
    public boolean canRedo() { return commandHistory.canRedo(); }
    
        // ========== 命令历史统计方法 ==========

    /**
     * 获取可撤销命令数量
     * @return 可撤销命令数量
     */
    public int getUndoCount() {
        return commandHistory.getUndoCount();
    }

    /**
     * 获取可重做命令数量
     * @return 可重做命令数量
     */
    public int getRedoCount() {
        return commandHistory.getRedoCount();
    }

    /**
     * 获取最大历史记录大小
     * @return 最大历史记录条数
     */
    public int getMaxHistorySize() {
        return commandHistory.getMaxHistorySize();
    }

    /**
     * 设置最大历史记录大小
     * @param maxHistorySize 最大历史记录条数
     */
    public void setMaxHistorySize(int maxHistorySize) {
        commandHistory.setMaxHistorySize(maxHistorySize);
    }

    /**
     * 获取命令历史描述
     * @return 命令历史描述字符串
     */
    public String getCommandHistoryDescription() {
        return commandHistory.getHistoryDescription();
    }
    
    public CommandHistory getCommandHistory() { return commandHistory; }
    
    public void setCommandHistory(CommandHistory commandHistory) {
        if (commandHistory == null) throw new IllegalArgumentException("命令历史管理器不能为null");
        this.commandHistory = commandHistory;
    }
    
    public void clearHistory() {
        commandHistory.clear();
        System.out.println("已清空所有命令历史");
    }
    
    public String getStatus() {
        return String.format("命令执行器状态: 可撤销%d条, 可重做%d条, 监听器%d个", 
                           commandHistory.getUndoCount(), 
                           commandHistory.getRedoCount(),
                           listeners.size());
    }
    
    // 观察者模式实现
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
        if (!loggingEnabled) return;
        
        for (CommandListener listener : listeners) {
            try {
                listener.onCommandEvent(event);
            } catch (Exception e) {
                System.err.println("监听器执行失败: " + e.getMessage());
            }
        }
    }
    
    public void enableLogging() { this.loggingEnabled = true; }
    public void disableLogging() { this.loggingEnabled = false; }
    public boolean isLoggingEnabled() { return loggingEnabled; }
    
    @Override
    public String toString() {
        return String.format("CommandExecutor{history=%s, listeners=%d, logging=%s}", 
                           commandHistory, listeners.size(), loggingEnabled);
    }
}