package com.qz.editor.command.impl.workspace;

import com.qz.editor.command.Command;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 显示目录树命令
 */
public class DirTreeCommand implements Command {
    private String path; // 目录路径，如果为null显示当前目录
    private List<String> treeOutput; // 用于测试
    
    public DirTreeCommand() {
        this(null);
    }
    
    public DirTreeCommand(String path) {
        this.path = path;
        this.treeOutput = new ArrayList<>();
    }
    
    @Override
    public void execute() {
        String currentPath = path != null ? path : ".";
        displayDirectoryTree(currentPath, "", true);
    }
    
    private void displayDirectoryTree(String directoryPath, String prefix, boolean isLast) {
        try {
            Path dirPath = Paths.get(directoryPath).toAbsolutePath();
            File directory = dirPath.toFile();
            
            if (!directory.exists() || !directory.isDirectory()) {
                System.out.println(prefix + "└── [目录不存在: " + directoryPath + "]");
                treeOutput.add(prefix + "└── [目录不存在: " + directoryPath + "]");
                return;
            }
            
            // 显示当前目录
            String currentLine = prefix + (isLast ? "└── " : "├── ") + directory.getName() + "/";
            System.out.println(currentLine);
            treeOutput.add(currentLine);
            
            File[] files = directory.listFiles();
            if (files == null) return;
            
            // 分离目录和文件
            List<File> directories = new ArrayList<>();
            List<File> fileList = new ArrayList<>();
            
            for (File file : files) {
                if (file.isDirectory()) {
                    directories.add(file);
                } else {
                    fileList.add(file);
                }
            }
            
            // 显示子目录
            String newPrefix = prefix + (isLast ? "    " : "│   ");
            for (int i = 0; i < directories.size(); i++) {
                boolean lastDir = (i == directories.size() - 1) && fileList.isEmpty();
                displayDirectoryTree(directories.get(i).getPath(), newPrefix, lastDir);
            }
            
            // 显示文件
            for (int i = 0; i < fileList.size(); i++) {
                boolean lastFile = (i == fileList.size() - 1);
                String fileLine = newPrefix + (lastFile ? "└── " : "├── ") + fileList.get(i).getName();
                System.out.println(fileLine);
                treeOutput.add(fileLine);
            }
            
        } catch (Exception e) {
            String errorLine = prefix + "└── [错误: " + e.getMessage() + "]";
            System.out.println(errorLine);
            treeOutput.add(errorLine);
        }
    }
    
    @Override
    public void undo() {
        // 显示命令不需要撤销
    }
    
    @Override
    public String getDescription() {
        return "dir-tree" + (path != null ? " " + path : "");
    }
    
    @Override
    public boolean isUndoable() {
        return false;
    }
    
    public List<String> getTreeOutput() {
        return treeOutput;
    }
    
    public String getPath() {
        return path;
    }
}