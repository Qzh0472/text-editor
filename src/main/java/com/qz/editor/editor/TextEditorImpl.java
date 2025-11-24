package com.qz.editor.editor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.qz.editor.command.Command;

/**
 * 文本编辑器具体实现类
 * 实现文本编辑器的核心功能，使用行数组存储文本内容
 */
public class TextEditorImpl implements TextEditor {
    
    private List<String> lines;
    private String filePath;
    private boolean modified;
    private String encoding;
    
    /**
     * 默认构造函数
     */
    public TextEditorImpl() {
        this.lines = new ArrayList<>();
        this.modified = false;
        this.encoding = StandardCharsets.UTF_8.name();
    }
    
    /**
     * 带文件路径的构造函数
     * @param filePath 文件路径
     */
    public TextEditorImpl(String filePath) {
        this();
        this.filePath = filePath;
    }
    
    @Override
    public void load(String filePath) {
        try {
            if (Files.exists(Paths.get(filePath))) {
                // 文件存在，读取内容
                List<String> fileLines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
                this.lines = new ArrayList<>(fileLines);
                this.filePath = filePath;
                this.modified = false;
            } else {
                // 文件不存在，创建新文件
                this.lines = new ArrayList<>();
                this.filePath = filePath;
                this.modified = true;
            }
        } catch (IOException e) {
            throw new RuntimeException("加载文件失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void save(String filePath) {
        String savePath = filePath != null ? filePath : this.filePath;
        if (savePath == null) {
            throw new IllegalStateException("未指定保存路径");
        }
        
        try {
            Files.write(Paths.get(savePath), getContent().getBytes(StandardCharsets.UTF_8));
            this.filePath = savePath;
            this.modified = false;
        } catch (IOException e) {
            throw new RuntimeException("保存文件失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<String> getLines() {
        return new ArrayList<>(lines); // 返回副本以保护内部数据
    }
    
    @Override
    public void setLines(List<String> lines) {
        this.lines = new ArrayList<>(lines != null ? lines : new ArrayList<>());
        this.modified = true;
    }
    
    @Override
    public boolean isModified() {
        return modified;
    }
    
    @Override
    public void setModified(boolean modified) {
        this.modified = modified;
    }
    
    @Override
    public String getFilePath() {
        return filePath;
    }
    
    @Override
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    @Override
    public boolean canUndo() {
        // 在具体实现中，这里应该委托给CommandManager
        // 暂时返回false，后续与命令管理器集成
        return false;
    }
    
    @Override
    public boolean canRedo() {
        // 在具体实现中，这里应该委托给CommandManager
        // 暂时返回false，后续与命令管理器集成
        return false;
    }
    
    @Override
    public String getEncoding() {
        return encoding;
    }
    
    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }
    
    // ========== 文本编辑操作实现 ==========
    
    @Override
    public void append(String text) {
        if (text == null) {
            throw new IllegalArgumentException("追加文本不能为null");
        }
        lines.add(text);
        modified = true;
    }
    
    @Override
    public void insert(int line, int col, String text) {
        validatePosition(line, col);
        
        if (text == null) {
            throw new IllegalArgumentException("插入文本不能为null");
        }

        // 如果文本包含换行符，需要特殊处理
        if (text.contains("\n")) {
            insertWithNewlines(line, col, text);
            return;
        }
        
        String currentLine = lines.get(line - 1);
        StringBuilder newLine = new StringBuilder();
        
        // 插入位置前的文本
        if (col > 1) {
            newLine.append(currentLine.substring(0, col - 1));
        }
        
        // 插入的文本
        newLine.append(text);
        
        // 插入位置后的文本
        if (col <= currentLine.length()) {
            newLine.append(currentLine.substring(col - 1));
        }
        
        lines.set(line - 1, newLine.toString());
        modified = true;
    }

/**
 * 处理包含换行符的插入操作
 */
private void insertWithNewlines(int line, int col, String text) {
    String currentLine = lines.get(line - 1);
    
    // 分割插入的文本
    String[] textLines = text.split("\n", -1); // -1 保留末尾空字符串
    
    // 第一行：当前行的前半部分（到插入位置之前） + 插入文本的第一行
    String firstPart = col > 1 ? currentLine.substring(0, col - 1) : "";
    String firstLine = firstPart + textLines[0];
    
    // 最后一行：插入文本的最后一行 + 当前行的后半部分（从插入位置开始）
    // 注意：这里的关键是 col - 1 是插入位置，我们需要保留从插入位置开始的所有内容
    String lastPart = currentLine.substring(col - 1);
    String lastLine = textLines[textLines.length - 1] + lastPart;
    
    // 构建新的行列表
    List<String> newLines = new ArrayList<>();
    
    // 添加插入位置之前的所有行
    for (int i = 0; i < line - 1; i++) {
        newLines.add(lines.get(i));
    }
    
    // 添加第一行
    newLines.add(firstLine);
    
    // 添加中间的行（如果有）
    for (int i = 1; i < textLines.length - 1; i++) {
        newLines.add(textLines[i]);
    }
    
    // 添加最后一行
    newLines.add(lastLine);
    
    // 添加插入位置之后的所有行
    for (int i = line; i < lines.size(); i++) {
        newLines.add(lines.get(i));
    }
    
    // 更新行列表
    lines = newLines;
    modified = true;
}
    
    @Override
    public void delete(int line, int col, int length) {
        validatePosition(line, col);
        
        if (length <= 0) {
            throw new IllegalArgumentException("删除长度必须大于0");
        }
        
        String currentLine = lines.get(line - 1);
        
        // 检查删除范围是否越界
        if (col - 1 + length > currentLine.length()) {
            throw new IllegalArgumentException(
                String.format("删除长度超出行尾: 行%d, 位置%d, 长度%d, 行长度%d", 
                            line, col, length, currentLine.length()));
        }
        
        StringBuilder newLine = new StringBuilder();
        
        // 删除位置前的文本
        if (col > 1) {
            newLine.append(currentLine.substring(0, col - 1));
        }
        
        // 删除位置后的文本（跳过被删除的部分）
        if (col - 1 + length < currentLine.length()) {
            newLine.append(currentLine.substring(col - 1 + length));
        }
        
        lines.set(line - 1, newLine.toString());
        modified = true;
    }
    
    @Override
    public void replace(int line, int col, int length, String text) {
        validatePosition(line, col);
        
        if (length < 0) {
            throw new IllegalArgumentException("替换长度不能为负数");
        }
        
        if (text == null) {
            text = ""; // 允许用空字符串替换（相当于删除）
        }
        
        String currentLine = lines.get(line - 1);
        
        // 检查替换范围是否越界
        if (col - 1 + length > currentLine.length()) {
            throw new IllegalArgumentException(
                String.format("替换长度超出行尾: 行%d, 位置%d, 长度%d, 行长度%d", 
                            line, col, length, currentLine.length()));
        }
        
        StringBuilder newLine = new StringBuilder();
        
        // 替换位置前的文本
        if (col > 1) {
            newLine.append(currentLine.substring(0, col - 1));
        }
        
        // 替换的文本
        newLine.append(text);
        
        // 替换位置后的文本
        if (col - 1 + length < currentLine.length()) {
            newLine.append(currentLine.substring(col - 1 + length));
        }
        
        lines.set(line - 1, newLine.toString());
        modified = true;
    }
    
    @Override
    public List<String> show(int startLine, int endLine) {
        if (startLine < 1 || endLine > lines.size() || startLine > endLine) {
            throw new IllegalArgumentException(
                String.format("行号范围无效: startLine=%d, endLine=%d, totalLines=%d", 
                            startLine, endLine, lines.size()));
        }
        
        List<String> result = new ArrayList<>();
        for (int i = startLine - 1; i < endLine; i++) {
            result.add(String.format("%d: %s", i + 1, lines.get(i)));
        }
        return result;
    }
    
    // ========== 辅助方法 ==========
    
    /**
     * 验证位置是否有效
     * @param line 行号
     * @param col 列号
     * @throws IllegalArgumentException 如果位置无效
     */
    private void validatePosition(int line, int col) {
        if (line < 1 || line > lines.size()) {
            throw new IllegalArgumentException(
                String.format("行号越界: %d (有效范围: 1-%d)", line, lines.size()));
        }
        
        String currentLine = lines.get(line - 1);
        if (col < 1 || col > currentLine.length() + 1) {
            throw new IllegalArgumentException(
                String.format("列号越界: %d (有效范围: 1-%d)", col, currentLine.length() + 1));
        }
    }
    
    /**
     * 获取编辑器状态信息
     * @return 状态信息字符串
     */
    public String getStatus() {
        return String.format("文件: %s, 行数: %d, 修改状态: %s", 
                           filePath != null ? filePath : "未保存", 
                           lines.size(), 
                           modified ? "已修改" : "未修改");
    }
    
    @Override
    public String toString() {
        return String.format("TextEditorImpl{filePath='%s', lines=%d, modified=%s}", 
                           filePath, lines.size(), modified);
    }

    /**
     * 执行命令
     * @param command 要执行的命令
     */
    @Override
    public void executeCommand(Command command) {
        // 这里可以委托给 CommandExecutor
        // 暂时简单执行
        if (command != null) {
            command.execute();
        }
    }

    /**
     * 撤销操作
     */
    @Override
    public void undo() {
        // 这里可以委托给 CommandHistory
        // 暂时简单实现
        System.out.println("撤销操作");
    }

    /**
     * 重做操作
     */
    @Override
    public void redo() {
        // 这里可以委托给 CommandHistory
        // 暂时简单实现
        System.out.println("重做操作");
    }
    
    /**
     * 检查是否包含指定文本
     * @param text 要搜索的文本
     * @return true表示包含该文本
     */
    public boolean contains(String text) {
        if (text == null) return false;
        
        for (String line : lines) {
            if (line.contains(text)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 查找文本出现的位置
     * @param text 要查找的文本
     * @return 位置列表，每个位置格式为 "行:列"
     */
    public List<String> findText(String text) {
        List<String> positions = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return positions;
        }
        
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int index = 0;
            while ((index = line.indexOf(text, index)) != -1) {
                positions.add(String.format("%d:%d", i + 1, index + 1));
                index += text.length();
            }
        }
        return positions;
    }


}
