package edu.najah.command;

import edu.najah.audit.AuditLog;
import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {

    private final Deque<BookingCommand> undoStack = new ArrayDeque<>();
    private final Deque<BookingCommand> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void executeCommand(BookingCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        if (auditLog != null) {
            auditLog.record("EXECUTE: " + command.getDescription());
        }
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to undo");
        }
        BookingCommand command = undoStack.peek();
        command.undo();
        undoStack.pop();
        redoStack.push(command);
        if (auditLog != null) {
            auditLog.record("UNDO: " + command.getDescription());
        }
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to redo");
        }
        BookingCommand command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        if (auditLog != null) {
            auditLog.record("REDO: " + command.getDescription());
        }
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}