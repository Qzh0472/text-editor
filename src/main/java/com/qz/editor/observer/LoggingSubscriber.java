package com.qz.editor.observer;

/**
 * 日志订阅者（简化版）
 */
public class LoggingSubscriber implements CommandListener {
    
    private boolean enabled = true;
    
    @Override
    public void onCommandEvent(CommandEvent event) {
        if (!enabled) return;
        
        try {
            String logMessage = event.getDescription();
            
            switch (event.getEventType()) {
                case AFTER_EXECUTE:
                case UNDO:
                case REDO:
                    System.out.println("[INFO] " + logMessage);
                    break;
                case EXECUTE_FAILED:
                case UNDO_FAILED:
                case REDO_FAILED:
                    System.err.println("[ERROR] " + logMessage);
                    break;
                default:
                    System.out.println("[DEBUG] " + logMessage);
                    break;
            }
        } catch (Exception e) {
            System.err.println("日志记录失败: " + e.getMessage());
        }
    }
    
    public void enable() { this.enabled = true; }
    public void disable() { this.enabled = false; }
    public boolean isEnabled() { return enabled; }
}