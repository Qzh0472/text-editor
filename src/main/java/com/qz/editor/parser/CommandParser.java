package com.qz.editor.parser;

import com.qz.editor.command.Command;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.command.impl.workspace.*;
import com.qz.editor.command.impl.text.*;
import com.qz.editor.command.impl.logging.*;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * 命令解析器
 * 将用户输入字符串解析为具体的命令对象
 */
public class CommandParser {
    private Workspace workspace;
    
    public CommandParser(Workspace workspace) {
        this.workspace = workspace;
    }
    
    /**
     * 解析命令字符串
     * @param input 用户输入的命令字符串
     * @return 对应的命令对象
     * @throws IllegalArgumentException 如果命令格式错误或不被支持
     */
    public Command parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("命令不能为空");
        }
        
        String[] tokens = input.trim().split("\\s+");
        String commandName = tokens[0].toLowerCase();
        
        try {
            switch (commandName) {
                case "load":
                    return parseLoadCommand(tokens);
                case "save":
                    return parseSaveCommand(tokens);
                case "init":
                    return parseInitCommand(tokens);
                case "close":
                    return parseCloseCommand(tokens);
                case "edit":
                    return parseEditCommand(tokens);
                case "editor-list":
                    return new EditorListCommand(workspace);
                case "dir-tree":
                    return parseDirTreeCommand(tokens);
                case "undo":
                    return new UndoCommand(workspace);
                case "redo":
                    return new RedoCommand(workspace);
                case "exit":
                    return new ExitCommand(new com.qz.editor.workspace.WorkspaceManager(workspace));
                    
                // 文本编辑命令
                case "append":
                    return parseAppendCommand(tokens, input);
                case "insert":
                    return parseInsertCommand(tokens, input);
                case "delete":
                    return parseDeleteCommand(tokens);
                case "replace":
                    return parseReplaceCommand(tokens, input);
                case "show":
                    return parseShowCommand(tokens);
                    
                // 日志命令
                case "log-on":
                    return parseLogOnCommand(tokens);
                case "log-off":
                    return parseLogOffCommand(tokens);
                case "log-show":
                    return parseLogShowCommand(tokens);
                    
                case "help":
                    return new HelpCommand();
                    
                default:
                    throw new IllegalArgumentException("未知命令: " + commandName);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("命令解析错误: " + e.getMessage(), e);
        }
    }
    
    // ========== 工作区命令解析 ==========
    
    private Command parseLoadCommand(String[] tokens) {
        if (tokens.length < 2) {
            throw new IllegalArgumentException("load 命令需要文件路径参数");
        }
        return new LoadCommand(workspace, tokens[1]);
    }
    
    private Command parseSaveCommand(String[] tokens) {
        if (tokens.length == 1) {
            return new SaveCommand(workspace); // save
        } else if ("all".equals(tokens[1])) {
            return new SaveCommand(workspace, "all"); // save all
        } else {
            return new SaveCommand(workspace, tokens[1]); // save <file>
        }
    }
    
    private Command parseInitCommand(String[] tokens) {
        if (tokens.length < 2) {
            throw new IllegalArgumentException("init 命令需要文件路径参数");
        }
        boolean withLog = tokens.length > 2 && "with-log".equals(tokens[2]);
        return new InitCommand(workspace, tokens[1], withLog);
    }
    
    private Command parseCloseCommand(String[] tokens) {
        if (tokens.length == 1) {
            return new CloseCommand(workspace); // close
        } else {
            return new CloseCommand(workspace, tokens[1]); // close <file>
        }
    }
    
    private Command parseEditCommand(String[] tokens) {
        if (tokens.length < 2) {
            throw new IllegalArgumentException("edit 命令需要文件路径参数");
        }
        return new EditCommand(workspace, tokens[1]);
    }
    
    private Command parseDirTreeCommand(String[] tokens) {
        if (tokens.length == 1) {
            return new DirTreeCommand(); // dir-tree
        } else {
            return new DirTreeCommand(tokens[1]); // dir-tree <path>
        }
    }
    
    // ========== 文本编辑命令解析 ==========
    
    private Command parseAppendCommand(String[] tokens, String originalInput) {
        String text = extractQuotedText(originalInput);
        if (text == null) {
            throw new IllegalArgumentException("append 命令需要文本参数，用双引号包裹");
        }
        checkActiveEditor();
        return new AppendCommand(workspace.getActiveEditor(), text);
    }
    
    private Command parseInsertCommand(String[] tokens, String originalInput) {
        if (tokens.length < 2) {
            throw new IllegalArgumentException("insert 命令需要位置参数");
        }
        
        // 解析位置格式 line:col
        String[] position = tokens[1].split(":");
        if (position.length != 2) {
            throw new IllegalArgumentException("位置格式错误，应为 line:col");
        }
        
        int line = Integer.parseInt(position[0]);
        int col = Integer.parseInt(position[1]);
        String text = extractQuotedText(originalInput);
        
        if (text == null) {
            throw new IllegalArgumentException("insert 命令需要文本参数，用双引号包裹");
        }
        
        checkActiveEditor();
        return new InsertCommand(workspace.getActiveEditor(), line, col, text);
    }
    
    private Command parseDeleteCommand(String[] tokens) {
        if (tokens.length < 3) {
            throw new IllegalArgumentException("delete 命令需要位置和长度参数");
        }
        
        // 解析位置格式 line:col
        String[] position = tokens[1].split(":");
        if (position.length != 2) {
            throw new IllegalArgumentException("位置格式错误，应为 line:col");
        }
        
        int line = Integer.parseInt(position[0]);
        int col = Integer.parseInt(position[1]);
        int length = Integer.parseInt(tokens[2]);
        
        checkActiveEditor();
        return new DeleteCommand(workspace.getActiveEditor(), line, col, length);
    }
    
    private Command parseReplaceCommand(String[] tokens, String originalInput) {
        if (tokens.length < 3) {
            throw new IllegalArgumentException("replace 命令需要位置、长度和文本参数");
        }
        
        // 解析位置格式 line:col
        String[] position = tokens[1].split(":");
        if (position.length != 2) {
            throw new IllegalArgumentException("位置格式错误，应为 line:col");
        }
        
        int line = Integer.parseInt(position[0]);
        int col = Integer.parseInt(position[1]);
        int length = Integer.parseInt(tokens[2]);
        String text = extractQuotedText(originalInput);
        
        if (text == null) {
            throw new IllegalArgumentException("replace 命令需要文本参数，用双引号包裹");
        }
        
        checkActiveEditor();
        return new ReplaceCommand(workspace.getActiveEditor(), line, col, length, text);
    }
    
    private Command parseShowCommand(String[] tokens) {
        checkActiveEditor();
        
        if (tokens.length == 1) {
            return new ShowCommand(workspace.getActiveEditor()); // show
        } else if (tokens.length == 2) {
            // 解析范围格式 start:end
            String[] range = tokens[1].split(":");
            if (range.length != 2) {
                throw new IllegalArgumentException("范围格式错误，应为 start:end");
            }
            int start = Integer.parseInt(range[0]);
            int end = Integer.parseInt(range[1]);
            return new ShowCommand(workspace.getActiveEditor(), start, end);
        } else {
            throw new IllegalArgumentException("show 命令参数错误");
        }
    }
    
    // ========== 日志命令解析 ==========
    
    private Command parseLogOnCommand(String[] tokens) {
        if (tokens.length == 1) {
            return new LogOnCommand(workspace); // log-on
        } else {
            return new LogOnCommand(workspace, tokens[1]); // log-on <file>
        }
    }
    
    private Command parseLogOffCommand(String[] tokens) {
        if (tokens.length == 1) {
            return new LogOffCommand(workspace); // log-off
        } else {
            return new LogOffCommand(workspace, tokens[1]); // log-off <file>
        }
    }
    
    private Command parseLogShowCommand(String[] tokens) {
        if (tokens.length == 1) {
            // 需要活动文件路径
            if (workspace.getActiveEditor() == null || workspace.getActiveEditor().getFilePath() == null) {
                throw new IllegalArgumentException("没有活动文件，请指定文件路径");
            }
            return new LogShowCommand(workspace.getActiveEditor().getFilePath());
        } else {
            return new LogShowCommand(tokens[1]); // log-show <file>
        }
    }
    
    // ========== 辅助方法 ==========
    
    /**
     * 从输入字符串中提取双引号内的文本
     */
    private String extractQuotedText(String input) {
        Pattern pattern = Pattern.compile("\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * 检查是否有活动编辑器
     */
    private void checkActiveEditor() {
        if (workspace.getActiveEditor() == null) {
            throw new IllegalStateException("没有活动文件，请先加载或创建文件");
        }
    }
    
    /**
     * 获取支持的命令列表（用于帮助信息）
     */
    public String getSupportedCommands() {
        return "支持的命令:\n" +
               "工作区命令:\n" +
               "  load <file>          - 加载文件\n" +
               "  save [file|all]      - 保存文件\n" +
               "  init <file> [with-log] - 创建新文件\n" +
               "  close [file]         - 关闭文件\n" +
               "  edit <file>          - 切换活动文件\n" +
               "  editor-list          - 显示文件列表\n" +
               "  dir-tree [path]      - 显示目录树\n" +
               "  undo                 - 撤销\n" +
               "  redo                 - 重做\n" +
               "  exit                 - 退出程序\n" +
               "\n" +
               "文本编辑命令:\n" +
               "  append \"text\"        - 追加文本\n" +
               "  insert <line:col> \"text\" - 插入文本\n" +
               "  delete <line:col> <len> - 删除文本\n" +
               "  replace <line:col> <len> \"text\" - 替换文本\n" +
               "  show [start:end]     - 显示内容\n" +
               "\n" +
               "日志命令:\n" +
               "  log-on [file]        - 启用日志\n" +
               "  log-off [file]       - 关闭日志\n" +
               "  log-show [file]      - 显示日志\n" +
               "\n" +
               "其他命令:\n" +
               "  help                 - 显示帮助信息\n";
    }
    
    /**
     * 帮助命令（内部类）
     */
    private class HelpCommand implements Command {
        @Override
        public void execute() {
            System.out.println(getSupportedCommands());
        }
        
        @Override
        public void undo() {
            // 帮助命令不需要撤销
        }
        
        @Override
        public String getDescription() {
            return "help";
        }
        
        @Override
        public boolean isUndoable() {
            return false;
        }
    }
}
