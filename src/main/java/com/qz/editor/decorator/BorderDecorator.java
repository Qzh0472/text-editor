package com.qz.editor.decorator;

import java.util.ArrayList;
import java.util.List;

public class BorderDecorator implements TextDisplayDecorator {
    
    private TextDisplayDecorator decorator;
    private int borderWidth;
    
    public BorderDecorator() { this(null, 80); }
    public BorderDecorator(TextDisplayDecorator decorator) { this(decorator, 80); }
    public BorderDecorator(TextDisplayDecorator decorator, int borderWidth) {
        this.decorator = decorator;
        this.borderWidth = borderWidth;
    }
    
    @Override
    public String decorateLine(int lineNumber, String line) {
        String content = decorator != null ? decorator.decorateLine(lineNumber, line) : line;
        int spacesNeeded = Math.max(0, borderWidth - content.length() - 4);
        StringBuilder padding = new StringBuilder();
        for (int i = 0; i < spacesNeeded; i++) padding.append(" ");
        return "│ " + content + padding.toString() + " │";
    }
    
    @Override
    public List<String> decorateAllLines(List<String> lines) {
        List<String> decorated = new ArrayList<>();
        StringBuilder topBorder = new StringBuilder("┌");
        for (int i = 0; i < borderWidth - 2; i++) topBorder.append("─");
        topBorder.append("┐");
        decorated.add(topBorder.toString());
        
        List<String> contentLines = decorator != null ? decorator.decorateAllLines(lines) : lines;
        for (String line : contentLines) decorated.add(decorateLine(0, line));
        
        StringBuilder bottomBorder = new StringBuilder("└");
        for (int i = 0; i < borderWidth - 2; i++) bottomBorder.append("─");
        bottomBorder.append("┘");
        decorated.add(bottomBorder.toString());
        return decorated;
    }
    
    @Override
    public String getDescription() { return "边框装饰器（宽度：" + borderWidth + "）"; }
    public int getBorderWidth() { return borderWidth; }
    public void setBorderWidth(int borderWidth) { this.borderWidth = borderWidth; }
    public TextDisplayDecorator getDecorator() { return decorator; }
    public void setDecorator(TextDisplayDecorator decorator) { this.decorator = decorator; }
}
