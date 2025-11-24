package com.qz.editor.integration;

import com.qz.editor.command.Command;
import com.qz.editor.command.CommandExecutor;
import com.qz.editor.command.CommandHistory;
import com.qz.editor.command.impl.text.AppendCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import com.qz.editor.observer.CommandEvent;
import com.qz.editor.observer.CommandListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CommandExecutor 集成测试
 * 测试命令执行器与命令、历史记录、观察者的集成
 */
public class CommandExecutorIntegrationTest {
    
    private CommandExecutor commandExecutor;
    private TextEditor textEditor;
    private TestCommandListener testListener;
    
    @BeforeEach
    void setUp() {
        commandExecutor = new CommandExecutor();
        textEditor = new TextEditorImpl();
        testListener = new TestCommandListener();
        commandExecutor.addListener(testListener);
    }
    
    @Test
    void testCommandExecutionWithHistory() {
        // 准备测试数据
        textEditor.append("Line 1");
        
        // 创建并执行命令
        Command appendCommand = new AppendCommand(textEditor, "Test Line");
        boolean result = commandExecutor.executeCommand(appendCommand);
        
        // 验证命令执行结果
        assertTrue(result, "命令应该执行成功");
        assertTrue(textEditor.getLines().contains("Test Line"), "文本应该包含新增的内容");
        assertTrue(commandExecutor.canUndo(), "应该有可撤销的命令");
        
        // 验证监听器收到事件
        assertTrue(testListener.hasReceivedEvent(CommandEvent.EventType.AFTER_EXECUTE), 
                   "监听器应该收到执行后事件");
    }
    
    @Test
    void testUndoRedoIntegration() {
        // 执行初始命令
        Command appendCommand1 = new AppendCommand(textEditor, "First Line");
        commandExecutor.executeCommand(appendCommand1);
        
        // 验证初始状态
        assertEquals(1, textEditor.getLineCount(), "应该有一行文本");
        assertTrue(commandExecutor.canUndo(), "应该可以撤销");
        assertFalse(commandExecutor.canRedo(), "不应该可以重做");
        
        // 执行撤销
        Command undoneCommand = commandExecutor.undo();
        assertNotNull(undoneCommand, "撤销应该返回命令");
        assertEquals(0, textEditor.getLineCount(), "撤销后应该没有文本");
        assertFalse(commandExecutor.canUndo(), "撤销后不应该可以再次撤销");
        assertTrue(commandExecutor.canRedo(), "撤销后应该可以重做");
        
        // 验证监听器收到撤销事件
        assertTrue(testListener.hasReceivedEvent(CommandEvent.EventType.UNDO), 
                   "监听器应该收到撤销事件");
        
        // 执行重做
        Command redoneCommand = commandExecutor.redo();
        assertNotNull(redoneCommand, "重做应该返回命令");
        assertEquals(1, textEditor.getLineCount(), "重做后应该恢复文本");
        
        // 验证监听器收到重做事件
        assertTrue(testListener.hasReceivedEvent(CommandEvent.EventType.REDO), 
                   "监听器应该收到重做事件");
    }
    
    @Test
    void testCommandHistoryIntegration() {
        // 执行多个命令
        commandExecutor.executeCommand(new AppendCommand(textEditor, "Line 1"));
        commandExecutor.executeCommand(new AppendCommand(textEditor, "Line 2"));
        commandExecutor.executeCommand(new AppendCommand(textEditor, "Line 3"));
        
        // 验证历史记录
        CommandHistory history = commandExecutor.getCommandHistory();
        assertEquals(3, history.getUndoCount(), "应该有3个可撤销命令");
        assertEquals(0, history.getRedoCount(), "不应该有可重做命令");
        
        // 执行撤销
        commandExecutor.undo();
        commandExecutor.undo();
        
        assertEquals(1, history.getUndoCount(), "撤销后应该有1个可撤销命令");
        assertEquals(2, history.getRedoCount(), "撤销后应该有2个可重做命令");
        
        // 验证文本状态
        assertEquals(1, textEditor.getLineCount(), "应该只剩下一行文本");
        assertEquals("Line 1", textEditor.getLine(1), "应该保留第一行");
    }
    
    @Test
    void testCommandExecutionFailure() {
        // 创建会失败的命令（null文本）
        Command invalidCommand = new AppendCommand(textEditor, null);
        
        boolean result = commandExecutor.executeCommand(invalidCommand);
        
        // 验证执行失败
        assertFalse(result, "命令应该执行失败");
        assertTrue(testListener.hasReceivedEvent(CommandEvent.EventType.EXECUTE_FAILED), 
                   "监听器应该收到执行失败事件");
    }
    
    @Test
    void testCommandExecutorStatus() {
        // 执行一些命令
        commandExecutor.executeCommand(new AppendCommand(textEditor, "Line 1"));
        commandExecutor.executeCommand(new AppendCommand(textEditor, "Line 2"));
        
        // 验证状态信息
        String status = commandExecutor.getStatus();
        assertNotNull(status, "状态信息不应该为null");
        assertTrue(status.contains("可撤销"), "状态信息应该包含撤销信息");
        assertTrue(status.contains("可重做"), "状态信息应该包含重做信息");
    }
    
    // 测试命令监听器实现
    private static class TestCommandListener implements CommandListener {
        private CommandEvent lastEvent;
        
        @Override
        public void onCommandEvent(CommandEvent event) {
            this.lastEvent = event;
        }
        
        public boolean hasReceivedEvent(CommandEvent.EventType eventType) {
            return lastEvent != null && lastEvent.getEventType() == eventType;
        }
        
        public CommandEvent getLastEvent() {
            return lastEvent;
        }
    }
}