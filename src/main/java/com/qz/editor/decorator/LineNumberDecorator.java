package com.qz.editor.decorator;

import java.util.ArrayList;
import java.util.List;

/**
 * 行号装饰器 - 为文本添加行号
 */
public class LineNumberDecorator implements TextDisplayDecorator {
    
    private boolean enabled;
    
    public LineNumberDecorator() {
        this.enabled = true;
    }
    
    public LineNumberDecorator(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public String decorateLine(int lineNumber, String line) {
        if (!enabled) {
            return line;
        }
        return String.format("%3d: %s", lineNumber, line);
    }
    
    @Override
    public List<String> decorateAllLines(List<String> lines) {
        if (!enabled) {
            return new ArrayList<>(lines);
        }
        
        List<String> decorated = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            decorated.add(decorateLine(i + 1, lines.get(i)));
        }
        return decorated;
    }
    
    @Override
    public String getDescription() {
        return "行号装饰器" + (enabled ? "（启用）" : "（禁用）");
    }
    
    public void enable() {
        this.enabled = true;
    }
    
    public void disable() {
        this.enabled = false;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
}