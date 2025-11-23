package com.qz.editor.editor;

import java.util.List;

/**
 * 编辑器基础接口
 * 定义所有类型编辑器共有的基本操作
 */
public interface Editor {
    
    void load(String filePath);
    void save(String filePath);
    List<String> getLines();
    void setLines(List<String> lines);
    boolean isModified();
    void setModified(boolean modified);
    
    String getFilePath();
    void setFilePath(String filePath);
    
    boolean canUndo();
    boolean canRedo();

    default String getEncoding() {
        return "UTF-8";
    }

    default int getLineCount() {
        return getLines().size();
    }
    
    default boolean isLoaded() {
        return getFilePath() != null && !getFilePath().isEmpty();
    }

    default void clear() {
        getLines().clear();
        setModified(true);
    }

    default String getContent() {
        return String.join("\n", getLines());
    }

    default void setContent(String content) {
        if (content == null) {
            setLines(new java.util.ArrayList<>());
        } else {
            setLines(java.util.Arrays.asList(content.split("\n")));
        }
        setModified(true);
    }
}