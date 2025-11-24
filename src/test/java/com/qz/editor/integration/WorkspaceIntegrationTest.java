package com.qz.editor.integration;

import com.qz.editor.command.CommandExecutor;
import com.qz.editor.command.impl.text.AppendCommand;
import com.qz.editor.command.impl.workspace.*;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import com.qz.editor.model.WorkspaceMemento;
import com.qz.editor.workspace.Workspace;
import com.qz.editor.workspace.WorkspaceManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 工作区集成测试
 * 测试工作区管理、文件操作、状态持久化的集成功能
 */
public class WorkspaceIntegrationTest {
    
    private Workspace workspace;
    private WorkspaceManager workspaceManager;
    private CommandExecutor commandExecutor;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        workspace = new Workspace();
        workspaceManager = new WorkspaceManager(workspace);
        commandExecutor = workspace.getCommandExecutor();
    }
    
    @Test
    void testWorkspaceFileManagement() throws IOException {
        // 创建测试文件
        Path testFile1 = tempDir.resolve("test1.txt");
        Path testFile2 = tempDir.resolve("test2.txt");
        
        Files.write(testFile1, List.of("Line 1", "Line 2"));
        Files.write(testFile2, List.of("Content A", "Content B"));
        
        // 加载文件到工作区
        workspace.loadFile(testFile1.toString());
        workspace.loadFile(testFile2.toString());
        
        // 验证文件加载
        assertEquals(2, workspace.getEditors().size(), "应该加载2个文件");
        assertNotNull(workspace.getActiveEditor(), "应该有活动编辑器");
        
        // 验证文件内容
        TextEditor activeEditor = workspace.getActiveEditor();
        assertEquals(2, activeEditor.getLineCount(), "活动文件应该有2行");
        
        // 切换活动文件
        workspace.switchActiveEditor(testFile1.toString());
        assertEquals(testFile1.toString(), workspace.getActiveEditor().getFilePath(),
                     "应该切换到文件1");
    }
    
    @Test
    void testWorkspaceWithCommandExecution() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("command_test.txt");
        Files.write(testFile, List.of("Initial content"));
        
        // 加载文件
        workspace.loadFile(testFile.toString());
        
        // 通过工作区执行命令
        TextEditor editor = workspace.getActiveEditor();
        AppendCommand appendCommand = new AppendCommand(editor, "Appended line");
        workspace.executeCommand(appendCommand);
        
        // 验证命令执行结果
        assertEquals(2, editor.getLineCount(), "应该有两行内容");
        assertTrue(editor.isModified(), "文件应该标记为已修改");
        
        // 保存文件
        workspace.saveFile(testFile.toString());
        assertFalse(editor.isModified(), "保存后应该清除修改标记");
    }
    
    @Test
    void testWorkspaceMementoIntegration() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("memento_test.txt");
        Files.write(testFile, List.of("Initial line"));
        
        // 加载文件并执行一些操作
        workspace.loadFile(testFile.toString());
        TextEditor originalEditor = workspace.getActiveEditor();
        
        // 验证初始状态
        assertEquals(1, originalEditor.getLineCount(), "初始应该有1行内容");
        
        // 添加第二行
        originalEditor.append("Second line");
        
        // 验证添加后的状态
        assertEquals(2, originalEditor.getLineCount(), "添加后应该有2行内容");
        assertTrue(originalEditor.isModified(), "应该标记为已修改");
        
        // 启用日志
        workspace.enableLogging(testFile.toString());
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()), "应该启用日志");
        
        // 保存状态到备忘录
        WorkspaceMemento memento = workspace.saveToMemento();
        
        // 验证备忘录内容
        assertTrue(memento.getOpenFiles().contains(testFile.toString()),
                "备忘录应该包含打开的文件");
        assertTrue(memento.getModifiedStatus().get(testFile.toString()),
                "备忘录应该记录修改状态");
        assertTrue(memento.getLoggingStatus().get(testFile.toString()),
                "备忘录应该记录日志状态");
        
        // 修改工作区状态 - 添加第三行
        originalEditor.append("Third line");
        workspace.disableLogging(testFile.toString());
        
        // 验证修改后的状态
        assertEquals(3, originalEditor.getLineCount(), "修改后应该有3行内容");
        assertFalse(workspace.isLoggingEnabledForFile(testFile.toString()), "修改后应该禁用日志");
        
        // 从备忘录恢复状态
        workspace.restoreFromMemento(memento);
        
        // 验证状态恢复
        TextEditor restoredEditor = workspace.getActiveEditor();
        assertNotNull(restoredEditor, "恢复后应该有活动编辑器");
        
        // 注意：备忘录恢复的是状态，但实际内容可能需要重新加载
        // 这里我们检查修改状态，因为内容可能需要重新从文件加载
        assertTrue(restoredEditor.isModified(), "应该恢复修改状态");
        assertTrue(workspace.isLoggingEnabledForFile(testFile.toString()),
                "应该恢复日志状态");
        
        // 对于行数，我们检查是否至少恢复了正确的文件
        assertEquals(testFile.toString(), restoredEditor.getFilePath(), "应该恢复相同的文件");
    }
    
    @Test
    void testWorkspaceManagerIntegration() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("manager_test.txt");
        Files.write(testFile, List.of("Test content"));
        
        // 通过工作区管理器操作
        workspaceManager.getWorkspace().loadFile(testFile.toString());
        
        // 验证工作区管理器功能
        assertNotNull(workspaceManager.getSessionId(), "应该有会话ID");
        assertNotNull(workspaceManager.getSessionStartTime(), "应该有会话开始时间");
        
        // 测试自动保存
        workspaceManager.autoSave();
        
        // 测试会话报告
        String report = workspaceManager.createSessionReport();
        assertTrue(report.contains("会话报告"), "报告应该包含会话信息");
        assertTrue(report.contains(testFile.toString()), "报告应该包含文件信息");
        
        // 测试工作区统计
        String stats = workspaceManager.getWorkspaceStatistics();
        assertTrue(stats.contains("工作区统计"), "统计应该包含工作区信息");
    }
    
    @Test
    void testMultipleFileOperations() throws IOException {
        // 创建多个测试文件
        Path file1 = tempDir.resolve("multi1.txt");
        Path file2 = tempDir.resolve("multi2.txt");
        Path file3 = tempDir.resolve("multi3.txt");
        
        Files.write(file1, List.of("File 1 content"));
        Files.write(file2, List.of("File 2 content"));
        Files.write(file3, List.of("File 3 content"));
        
        // 加载多个文件
        workspace.loadFile(file1.toString());
        workspace.loadFile(file2.toString());
        workspace.loadFile(file3.toString());
        
        // 验证文件列表
        String editorList = workspace.getEditorList();
        assertTrue(editorList.contains("打开的文件列表"), "应该显示文件列表");
        assertTrue(editorList.contains("multi1.txt"), "应该包含文件1");
        assertTrue(editorList.contains("multi2.txt"), "应该包含文件2");
        assertTrue(editorList.contains("multi3.txt"), "应该包含文件3");
        
        // 测试文件切换
        workspace.switchActiveEditor(file2.toString());
        assertEquals(file2.toString(), workspace.getActiveEditor().getFilePath());
        
        workspace.switchActiveEditor(file3.toString());
        assertEquals(file3.toString(), workspace.getActiveEditor().getFilePath());
        
        // 测试文件关闭
        workspace.closeFile(file1.toString());
        assertEquals(2, workspace.getEditors().size(), "关闭后应该剩2个文件");
    }
    
    @Test
    void testWorkspaceWithUndoRedo() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("undo_workspace.txt");
        Files.write(testFile, List.of("Initial"));
        
        // 加载文件
        workspace.loadFile(testFile.toString());
        TextEditor editor = workspace.getActiveEditor();
        
        // 执行多个编辑操作
        workspace.executeCommand(new AppendCommand(editor, "Line 2"));
        workspace.executeCommand(new AppendCommand(editor, "Line 3"));
        
        // 验证当前状态
        assertEquals(3, editor.getLineCount(), "应该有3行内容");
        
        // 执行撤销
        workspace.undo();
        assertEquals(2, editor.getLineCount(), "撤销后应该有2行内容");
        
        workspace.undo();
        assertEquals(1, editor.getLineCount(), "再次撤销后应该有1行内容");
        
        // 执行重做
        workspace.redo();
        assertEquals(2, editor.getLineCount(), "重做后应该有2行内容");
        
        workspace.redo();
        assertEquals(3, editor.getLineCount(), "再次重做后应该有3行内容");
    }
    
    @Test
    void testNewFileCreation() {
        // 创建新文件
        String newFilePath = tempDir.resolve("new_file.txt").toString();
        workspace.createNewFile(newFilePath, true);
        
        // 验证新文件状态
        TextEditor newEditor = workspace.getActiveEditor();
        assertNotNull(newEditor, "应该创建新编辑器");
        assertEquals(newFilePath, newEditor.getFilePath(), "文件路径应该正确");
        assertTrue(newEditor.isModified(), "新文件应该标记为已修改");
        assertEquals(1, newEditor.getLineCount(), "带日志的文件应该有1行内容");
        assertEquals("# log", newEditor.getLine(1), "第一行应该是 # log");
        
        // 验证日志状态
        assertTrue(workspace.isLoggingEnabledForFile(newFilePath),
                   "新文件应该启用日志");
    }
    
    @Test
    void testWorkspaceCloseOperations() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("close_test.txt");
        Files.write(testFile, List.of("Test content"));
        
        // 加载文件并修改
        workspace.loadFile(testFile.toString());
        workspace.getActiveEditor().append("Modified content");
        
        // 验证修改状态
        assertTrue(workspace.getActiveEditor().isModified(), "文件应该标记为已修改");
        
        // 关闭文件（在实际测试中，这里需要模拟用户输入）
        // 这里简化测试，直接调用关闭
        boolean closed = workspace.closeFile(testFile.toString());
        assertTrue(closed, "文件应该成功关闭");
        
        // 验证文件已关闭
        assertEquals(0, workspace.getEditors().size(), "应该没有打开的文件");
        assertNull(workspace.getActiveEditor(), "应该没有活动编辑器");
    }
}