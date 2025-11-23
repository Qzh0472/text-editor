package com.qz.editor.command.impl.logging;

import com.qz.editor.command.Command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 显示日志命令
 */
public class LogShowCommand implements Command {
    private String filePath; // 源文件路径，用于确定日志文件
    private List<String> logContent; // 日志内容
    
    public LogShowCommand(String filePath) {
        this.filePath = filePath;
    }
    
    @Override
    public void execute() {
        if (filePath == null) {
            System.out.println("错误: 未指定文件路径");
            return;
        }
        
        String logFilePath = "." + filePath + ".log";
        Path logPath = Paths.get(logFilePath);
        
        if (!Files.exists(logPath)) {
            System.out.println("日志文件不存在: " + logFilePath);
            return;
        }
        
        try {
            logContent = Files.readAllLines(logPath);
            
            System.out.println("=== 日志文件: " + logFilePath + " ===");
            if (logContent.isEmpty()) {
                System.out.println("（空日志）");
            } else {
                for (String line : logContent) {
                    System.out.println(line);
                }
            }
            System.out.println("=== 日志结束 ===");
            
        } catch (IOException e) {
            System.err.println("读取日志文件失败: " + e.getMessage());
        }
    }
    
    @Override
    public void undo() {
        // 显示命令不需要撤销
    }
    
    @Override
    public String getDescription() {
        return "log-show" + (filePath != null ? " " + filePath : "");
    }
    
    @Override
    public boolean isUndoable() {
        return false;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public List<String> getLogContent() {
        return logContent;
    }
}