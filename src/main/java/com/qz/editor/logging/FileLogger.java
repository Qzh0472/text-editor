package com.qz.editor.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class FileLogger implements Logger {
    private String logFilePath;
    
    public FileLogger(String sourceFilePath) {
        this.logFilePath = "." + sourceFilePath + ".log";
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
            System.err.println("日志记录失败: " + e.getMessage());
        }
    }
}