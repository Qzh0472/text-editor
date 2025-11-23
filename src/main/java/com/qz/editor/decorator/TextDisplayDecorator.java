package com.qz.editor.decorator;

import java.util.List;

/**
 * 文本显示装饰器接口
 */
public interface TextDisplayDecorator {
    
    /**
     * 装饰单行文本
     * @param lineNumber 行号
     * @param line 原始行内容
     * @return 装饰后的行内容
     */
    String decorateLine(int lineNumber, String line);
    
    /**
     * 装饰多行文本
     * @param lines 原始行列表
     * @return 装饰后的行列表
     */
    List<String> decorateAllLines(List<String> lines);
    
    /**
     * 获取装饰器描述
     * @return 装饰器描述
     */
    default String getDescription() {
        return "文本显示装饰器";
    }
}