package com.qz.editor;

import com.qz.editor.workspace.Workspace;
import com.qz.editor.workspace.WorkspaceManager;
import com.qz.editor.parser.CommandParser;
import com.qz.editor.command.Command;

import java.util.Scanner;

/**
 * 文本编辑器主程序
 * 提供命令行交互界面
 */
public class Main {
    private WorkspaceManager workspaceManager;
    private Workspace workspace;
    private CommandParser commandParser;
    private Scanner scanner;
    private boolean running;
    
    public Main() {
        this.workspaceManager = new WorkspaceManager();
        this.workspace = workspaceManager.getWorkspace();
        this.commandParser = new CommandParser(workspace);
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    /**
     * 启动编辑器
     */
    public void start() {
        System.out.println("=== 基于字符命令界面的文本编辑器 ===");
        System.out.println("版本: 1.0.0");
        System.out.println("输入 'help' 查看支持的命令");
        System.out.println("输入 'exit' 退出程序");
        System.out.println();
        
        // 显示初始状态
        displayStatus();
        
        // 主循环
        while (running) {
            try {
                System.out.print("editor> ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    continue;
                }
                
                // 处理特殊命令
                if (input.equalsIgnoreCase("exit")) {
                    running = false;
                    continue;
                }
                
                if (input.equalsIgnoreCase("help")) {
                    System.out.println(commandParser.getSupportedCommands());
                    continue;
                }
                
                if (input.equalsIgnoreCase("status")) {
                    displayStatus();
                    continue;
                }
                
                // 解析并执行命令
                Command command = commandParser.parse(input);
                workspace.executeCommand(command);
                
                // 自动保存工作区状态（可选）
                workspaceManager.autoSave();
                
            } catch (IllegalArgumentException e) {
                System.err.println("错误: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.err.println("错误: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("系统错误: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // 清理资源
        shutdown();
    }
    
    /**
     * 显示当前状态
     */
    private void displayStatus() {
        System.out.println(workspace.getStatus());
        if (workspace.getActiveEditor() != null) {
            String filePath = workspace.getActiveEditor().getFilePath();
            if (filePath != null) {
                System.out.println("活动文件: " + filePath);
                System.out.println("日志状态: " + 
                    (workspace.isLoggingEnabledForFile(filePath) ? "启用" : "禁用"));
            }
        }
        System.out.println();
    }
    
    /**
     * 关闭程序
     */
    private void shutdown() {
        System.out.println("正在关闭编辑器...");
        
        // 保存工作区状态
        workspaceManager.saveWorkspaceState();
        
        // 生成会话报告
        System.out.println("\n" + workspaceManager.createSessionReport());
        
        // 关闭扫描器
        scanner.close();
        
        System.out.println("感谢使用文本编辑器！");
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        Main editor = new Main();
        editor.start();
    }
}