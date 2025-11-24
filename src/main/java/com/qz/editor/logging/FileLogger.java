package com.qz.editor.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class FileLogger implements Logger {
    private String logFilePath;
    
    public FileLogger(String sourceFilePath) {
        // 修正：使用源文件的目录来创建日志文件
        Path sourcePath = Paths.get(sourceFilePath);
        String fileName = sourcePath.getFileName().toString();
        
        // 如果源文件有父目录，在父目录中创建日志文件
        if (sourcePath.getParent() != null) {
            this.logFilePath = sourcePath.getParent().resolve("." + fileName + ".log").toString();
        } else {
            // 如果没有父目录，在当前目录创建
            this.logFilePath = "." + fileName + ".log";
        }
    }
    
    @Override
    public void log(String level, String message) {
        try {
            String logEntry = "[" + java.time.LocalDateTime.now() + "] " + level + ": " + message + "\n";
            Files.write(Paths.get(logFilePath), 
                       logEntry.getBytes(),
                       StandardOpenOption.CREATE, 
                       StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("日志记录失败: " + e.getMessage() + " (路径: " + logFilePath + ")");
        }
    }
    
    // 添加获取日志文件路径的方法用于测试
    public String getLogFilePath() {
        return logFilePath;
    }
}