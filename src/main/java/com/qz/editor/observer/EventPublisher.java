package com.qz.editor.observer;

/**
 * 事件发布者接口
 */
public interface EventPublisher {
    void addListener(CommandListener listener);
    void removeListener(CommandListener listener);
    void notifyListeners(CommandEvent event);
}