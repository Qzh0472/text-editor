package com.qz.editor.command;

import java.util.Stack;

/**
 * 命令历史管理器
 * 负责管理命令的撤销和重做栈，实现命令模式的历史记录功能
 */
public class CommandHistory {
    
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;
    private int maxHistorySize;
    
    /**
     * 默认构造函数，最大历史记录为100条
     */
    public CommandHistory() {
        this(100);
    }
    
    /**
     * 带最大历史记录大小的构造函数
     * @param maxHistorySize 最大历史记录条数
     */
    public CommandHistory(int maxHistorySize) {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.maxHistorySize = maxHistorySize;
    }
    
    /**
     * 执行命令并添加到历史记录
     * @param command 要执行的命令
     */
    public void executeCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("命令不能为null");
        }
        
        // 执行命令
        command.execute();
        
        // 如果命令支持撤销，则添加到撤销栈
        if (command.isUndoable()) {
            undoStack.push(command);
            
            // 清空重做栈（新的命令执行后，重做历史失效）
            redoStack.clear();
            
            // 如果超过最大历史记录大小，移除最旧的命令
            if (undoStack.size() > maxHistorySize) {
                // 为了保持最新的命令，我们需要移除最旧的命令
                // 由于Stack不支持直接移除底部元素，我们创建一个新栈
                Stack<Command> newStack = new Stack<>();
                // 跳过第一个元素（最旧的）
                for (int i = 1; i < undoStack.size(); i++) {
                    newStack.push(undoStack.get(i));
                }
                undoStack = newStack;
            }
        }
    }
    
    /**
     * 撤销上一个命令
     * @return 被撤销的命令，如果没有可撤销的命令则返回null
     */
    public Command undo() {
        if (!canUndo()) {
            return null;
        }
        
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return command;
    }
    
    /**
     * 重做上一个撤销的命令
     * @return 被重做的命令，如果没有可重做的命令则返回null
     */
    public Command redo() {
        if (!canRedo()) {
            return null;
        }
        
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return command;
    }
    
    /**
     * 是否可以执行撤销操作
     * @return true表示可以撤销
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    /**
     * 是否可以执行重做操作
     * @return true表示可以重做
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    /**
     * 获取撤销栈中的命令数量
     * @return 可撤销的命令数量
     */
    public int getUndoCount() {
        return undoStack.size();
    }
    
    /**
     * 获取重做栈中的命令数量
     * @return 可重做的命令数量
     */
    public int getRedoCount() {
        return redoStack.size();
    }
    
    /**
     * 获取最大历史记录大小
     * @return 最大历史记录条数
     */
    public int getMaxHistorySize() {
        return maxHistorySize;
    }
    
    /**
     * 设置最大历史记录大小
     * @param maxHistorySize 最大历史记录条数
     */
    public void setMaxHistorySize(int maxHistorySize) {
        if (maxHistorySize < 1) {
            throw new IllegalArgumentException("最大历史记录大小必须大于0");
        }
        this.maxHistorySize = maxHistorySize;
        
        // 如果当前历史记录超过新的最大大小，需要截断
        while (undoStack.size() > maxHistorySize) {
            // 移除最旧的命令（栈底元素）
            Stack<Command> newStack = new Stack<>();
            for (int i = 1; i < undoStack.size(); i++) {
                newStack.push(undoStack.get(i));
            }
            undoStack = newStack;
        }
    }
    
    /**
     * 清空所有历史记录
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
    
    /**
     * 清空重做历史记录
     */
    public void clearRedoHistory() {
        redoStack.clear();
    }
    
    /**
     * 获取撤销栈顶的命令（不弹出）
     * @return 栈顶命令，如果栈为空则返回null
     */
    public Command peekUndo() {
        return undoStack.isEmpty() ? null : undoStack.peek();
    }
    
    /**
     * 获取重做栈顶的命令（不弹出）
     * @return 栈顶命令，如果栈为空则返回null
     */
    public Command peekRedo() {
        return redoStack.isEmpty() ? null : redoStack.peek();
    }
    
    /**
     * 获取历史记录统计信息
     * @return 统计信息字符串
     */
    public String getStatistics() {
        return String.format("命令历史统计: 可撤销%d条, 可重做%d条, 最大容量%d条", 
                           getUndoCount(), getRedoCount(), maxHistorySize);
    }
    
    /**
     * 获取撤销历史列表（从最新到最旧）
     * @return 撤销历史命令列表
     */
    public java.util.List<Command> getUndoHistory() {
        return new java.util.ArrayList<>(undoStack);
    }
    
    /**
     * 获取重做历史列表（从最新到最旧）
     * @return 重做历史命令列表
     */
    public java.util.List<Command> getRedoHistory() {
        return new java.util.ArrayList<>(redoStack);
    }
    
    /**
     * 获取完整的历史记录描述
     * @return 历史记录描述字符串
     */
    public String getHistoryDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 命令历史 ===\n");
        
        sb.append("撤销栈 (").append(undoStack.size()).append(" 条):\n");
        for (int i = undoStack.size() - 1; i >= 0; i--) {
            Command cmd = undoStack.get(i);
            sb.append("  ").append(undoStack.size() - i).append(". ")
              .append(cmd.getDescription()).append("\n");
        }
        
        sb.append("重做栈 (").append(redoStack.size()).append(" 条):\n");
        for (int i = redoStack.size() - 1; i >= 0; i--) {
            Command cmd = redoStack.get(i);
            sb.append("  ").append(redoStack.size() - i).append(". ")
              .append(cmd.getDescription()).append("\n");
        }
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return String.format("CommandHistory{undo=%d, redo=%d, max=%d}", 
                           undoStack.size(), redoStack.size(), maxHistorySize);
    }
}