package com.qz.editor.logging;

/**
 * 日志记录器接口
 */
public interface Logger {
    
    /**
     * 记录日志
     * @param level 日志级别
     * @param message 日志消息
     */
    void log(String level, String message);
    
    /**
     * 记录日志（使用默认级别）
     * @param message 日志消息
     */
    default void log(String message) {
        log("INFO", message);
    }
}