package com.qz.editor.observer;

/**
 * 命令监听器接口
 */
public interface CommandListener {
    void onCommandEvent(CommandEvent event);
}