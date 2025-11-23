package com.qz.editor.observer;

import java.time.LocalDateTime;

/**
 * 命令事件类
 */
public class CommandEvent {
    
    public enum EventType {
        BEFORE_EXECUTE, AFTER_EXECUTE, EXECUTE_FAILED,
        UNDO, UNDO_FAILED, REDO, REDO_FAILED
    }
    
    private final EventType eventType;
    private final String commandDescription;
    private final LocalDateTime timestamp;
    private final String exceptionMessage;
    
    public CommandEvent(EventType eventType, String commandDescription) {
        this.eventType = eventType;
        this.commandDescription = commandDescription;
        this.timestamp = LocalDateTime.now();
        this.exceptionMessage = null;
    }
    
    public CommandEvent(EventType eventType, String commandDescription, String exceptionMessage) {
        this.eventType = eventType;
        this.commandDescription = commandDescription;
        this.timestamp = LocalDateTime.now();
        this.exceptionMessage = exceptionMessage;
    }
    
    public EventType getEventType() { return eventType; }
    public String getCommandDescription() { return commandDescription; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getExceptionMessage() { return exceptionMessage; }
    public boolean hasException() { return exceptionMessage != null; }
    
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(timestamp).append("] ");
        sb.append(eventType.toString());
        
        if (commandDescription != null) {
            sb.append(": ").append(commandDescription);
        }
        
        if (hasException()) {
            sb.append(" - 异常: ").append(exceptionMessage);
        }
        
        return sb.toString();
    }
}