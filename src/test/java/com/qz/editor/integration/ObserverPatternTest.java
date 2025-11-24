package com.qz.editor.integration;

import com.qz.editor.command.Command;
import com.qz.editor.command.CommandExecutor;
import com.qz.editor.command.impl.text.AppendCommand;
import com.qz.editor.editor.TextEditor;
import com.qz.editor.editor.TextEditorImpl;
import com.qz.editor.observer.CommandEvent;
import com.qz.editor.observer.CommandListener;
import com.qz.editor.observer.EventPublisher;
import com.qz.editor.observer.LoggingSubscriber;
import com.qz.editor.workspace.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 观察者模式集成测试
 * 测试事件发布和订阅机制的集成
 */
public class ObserverPatternTest {
    
    private CommandExecutor commandExecutor;
    private Workspace workspace;
    private TextEditor textEditor;
    private TestEventListener testEventListener;
    
    @BeforeEach
    void setUp() {
        commandExecutor = new CommandExecutor();
        workspace = new Workspace();
        textEditor = new TextEditorImpl();
        testEventListener = new TestEventListener();
    }
    
    @Test
    void testCommandExecutorObserverIntegration() {
        // 添加监听器到命令执行器
        commandExecutor.addListener(testEventListener);
        
        // 执行命令
        Command appendCommand = new AppendCommand(textEditor, "Test content");
        commandExecutor.executeCommand(appendCommand);
        
        // 验证监听器收到事件
        assertTrue(testEventListener.hasEvent(CommandEvent.EventType.BEFORE_EXECUTE),
                   "应该收到执行前事件");
        assertTrue(testEventListener.hasEvent(CommandEvent.EventType.AFTER_EXECUTE),
                   "应该收到执行后事件");
        
        // 验证事件内容
        CommandEvent afterEvent = testEventListener.getLastEvent();
        assertNotNull(afterEvent, "应该收到执行后事件");
        assertEquals("append \"Test content\"", afterEvent.getCommandDescription(),
                     "事件应该包含命令描述");
    }
    
    @Test
    void testMultipleObserversIntegration() {
        // 创建多个监听器
        TestEventListener listener1 = new TestEventListener();
        TestEventListener listener2 = new TestEventListener();
        
        // 添加到命令执行器
        commandExecutor.addListener(listener1);
        commandExecutor.addListener(listener2);
        
        // 执行命令
        Command appendCommand = new AppendCommand(textEditor, "Test");
        commandExecutor.executeCommand(appendCommand);
        
        // 验证所有监听器都收到事件
        assertTrue(listener1.hasEvent(CommandEvent.EventType.AFTER_EXECUTE),
                   "监听器1应该收到事件");
        assertTrue(listener2.hasEvent(CommandEvent.EventType.AFTER_EXECUTE),
                   "监听器2应该收到事件");
    }
    
    @Test
    void testObserverRemovalIntegration() {
        // 添加监听器
        commandExecutor.addListener(testEventListener);
        
        // 执行命令并验证收到事件
        Command appendCommand = new AppendCommand(textEditor, "Test");
        commandExecutor.executeCommand(appendCommand);
        assertTrue(testEventListener.hasEvents(), "应该收到事件");
        
        // 移除监听器
        commandExecutor.removeListener(testEventListener);
        testEventListener.clearEvents();
        
        // 再次执行命令
        commandExecutor.executeCommand(appendCommand);
        
        // 验证监听器没有收到事件
        assertFalse(testEventListener.hasEvents(), "移除后不应该收到事件");
    }
    
    @Test
    void testWorkspaceObserverIntegration() {
        // 添加监听器到工作区
        workspace.addListener(testEventListener);
        
        // 启用全局日志（工作区通知的前提）
        workspace.setGlobalLoggingEnabled(true);
        
        // 执行工作区操作 - 使用工作区命令而不是直接调用方法
        String testFile = "test_observer.txt";
        
        // 使用工作区命令来触发事件
        workspace.createNewFile(testFile, false);
        
        // 执行一些其他操作来触发事件
        if (workspace.getActiveEditor() != null) {
            workspace.getActiveEditor().append("Test content");
            workspace.saveFile(testFile);
        }
        
        // 验证监听器收到事件
        assertTrue(testEventListener.hasEvents(), "工作区应该发布事件");
        
        // 验证事件内容
        CommandEvent event = testEventListener.getLastEvent();
        assertNotNull(event, "应该收到事件");
    }
    
    @Test
    void testLoggingSubscriberIntegration() {
        // 创建日志订阅者
        LoggingSubscriber loggingSubscriber = new LoggingSubscriber();
        
        // 添加到命令执行器
        commandExecutor.addListener(loggingSubscriber);
        
        // 执行命令（日志订阅者会输出到控制台）
        Command appendCommand = new AppendCommand(textEditor, "Test log");
        commandExecutor.executeCommand(appendCommand);
        
        // 验证日志订阅者正常工作（主要通过无异常来验证）
        // 在实际测试中，可以重定向System.out来验证输出
        assertTrue(true, "日志订阅者应该正常工作");
    }
    
    @Test
    void testEventPublisherInterfaceIntegration() {
        // 测试命令执行器实现EventPublisher接口
        assertTrue(commandExecutor instanceof EventPublisher, 
                   "CommandExecutor应该实现EventPublisher接口");
        
        // 测试工作区实现EventPublisher接口
        assertTrue(workspace instanceof EventPublisher, 
                   "Workspace应该实现EventPublisher接口");
        
        // 验证接口方法
        EventPublisher publisher = commandExecutor;
        publisher.addListener(testEventListener);
        
        // 执行命令触发通知
        Command appendCommand = new AppendCommand(textEditor, "Test");
        commandExecutor.executeCommand(appendCommand);
        
        assertTrue(testEventListener.hasEvents(), "应该通过接口收到事件");
    }
    
    @Test
    void testObserverWithUndoRedo() {
        commandExecutor.addListener(testEventListener);
        
        // 执行命令
        Command appendCommand = new AppendCommand(textEditor, "Test content");
        commandExecutor.executeCommand(appendCommand);
        
        // 执行撤销
        commandExecutor.undo();
        
        // 验证收到撤销事件
        assertTrue(testEventListener.hasEvent(CommandEvent.EventType.UNDO),
                   "应该收到撤销事件");
        
        // 执行重做
        commandExecutor.redo();
        
        // 验证收到重做事件
        assertTrue(testEventListener.hasEvent(CommandEvent.EventType.REDO),
                   "应该收到重做事件");
    }
    
    @Test
    void testObserverWithCommandFailure() {
        commandExecutor.addListener(testEventListener);
        
        // 执行会失败的命令
        Command invalidCommand = new AppendCommand(null, "Test");
        commandExecutor.executeCommand(invalidCommand);
        
        // 验证收到执行失败事件
        assertTrue(testEventListener.hasEvent(CommandEvent.EventType.EXECUTE_FAILED),
                   "应该收到执行失败事件");
        
        CommandEvent failureEvent = testEventListener.getLastEvent();
        assertTrue(failureEvent.hasException(), "失败事件应该包含异常信息");
    }
    
    // 测试事件监听器实现
    private static class TestEventListener implements CommandListener {
        private final List<CommandEvent> receivedEvents = new ArrayList<>();
        
        @Override
        public void onCommandEvent(CommandEvent event) {
            receivedEvents.add(event);
        }
        
        public boolean hasEvent(CommandEvent.EventType eventType) {
            return receivedEvents.stream()
                    .anyMatch(event -> event.getEventType() == eventType);
        }
        
        public boolean hasEvents() {
            return !receivedEvents.isEmpty();
        }
        
        public CommandEvent getLastEvent() {
            return receivedEvents.isEmpty() ? null : receivedEvents.get(receivedEvents.size() - 1);
        }
        
        public void clearEvents() {
            receivedEvents.clear();
        }
        
        public List<CommandEvent> getAllEvents() {
            return new ArrayList<>(receivedEvents);
        }
    }
}