package com.qz.editor.command;

/**
 * 命令模式接口
 * 封装所有编辑器操作，支持撤销/重做
 */
public interface Command {
    void execute();
    void undo();
    
    String getDescription();
    
    default boolean isUndoable() {
        return true;
    }

    default boolean requiresConfirmation() {
        return false;
    }

    default CommandType getType() {
        return CommandType.GENERAL;
    }
    
    enum CommandType {
        /** 工作区命令 */
        WORKSPACE,
        /** 文本编辑命令 */
        TEXT_EDIT,
        /** 显示命令 */
        DISPLAY,
        /** 日志命令 */
        LOGGING,
        /** 通用命令 */
        GENERAL
    }
}