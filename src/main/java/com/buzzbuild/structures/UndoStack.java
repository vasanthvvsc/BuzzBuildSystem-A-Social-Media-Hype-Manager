package com.buzzbuild.structures;

import java.util.Stack;
import java.util.List;
import java.util.ArrayList;

/**
 * ─────────────────────────────────────────────────────────────────
 * DSA: STACK
 * ─────────────────────────────────────────────────────────────────
 * Purpose  : Remember every action the user takes so they can be
 *            undone one at a time (like Ctrl+Z in any software).
 *
 * Why Stack (LIFO — Last In, First Out):
 *   - The most recent action is always at the TOP of the stack.
 *   - push() = save action    → O(1)
 *   - pop()  = undo action    → O(1)
 *   - peek() = preview undo   → O(1)
 *
 * Real-world analogy: A stack of plates — you always take the top
 * plate first (the most recently placed one).
 * ─────────────────────────────────────────────────────────────────
 */
public class UndoStack {

    /**
     * Inner class representing a single undoable action.
     * Stores everything needed to reverse the action.
     */
    public static class Action {
        public enum Type {
            MESSAGE_ASSIGNED,    // A message was assigned to an agency
            MESSAGE_PROCESSED    // A message status was changed
        }

        private Type type;
        private String messageId;
        private String agencyName;
        private String previousStatus;
        private List<String> hashtags; // To decrement counts on undo

        // Constructor for assignment undo
        public Action(Type type, String messageId, String agencyName, List<String> hashtags) {
            this.type = type;
            this.messageId = messageId;
            this.agencyName = agencyName;
            this.hashtags = new ArrayList<>(hashtags);
        }

        // Constructor for status-change undo
        public Action(Type type, String messageId, String agencyName, String previousStatus) {
            this.type = type;
            this.messageId = messageId;
            this.agencyName = agencyName;
            this.previousStatus = previousStatus;
            this.hashtags = new ArrayList<>();
        }

        public Type getType()           { return type; }
        public String getMessageId()    { return messageId; }
        public String getAgencyName()   { return agencyName; }
        public String getPreviousStatus(){ return previousStatus; }
        public List<String> getHashtags(){ return hashtags; }

        @Override
        public String toString() {
            if (type == Type.MESSAGE_ASSIGNED) {
                return String.format("Assignment of %s to %s", messageId, agencyName);
            } else {
                return String.format("Status change of %s (was: %s)", messageId, previousStatus);
            }
        }
    }

    // Java's Stack class — LIFO data structure backed by a Vector
    private Stack<Action> stack;

    // Maximum undo history to prevent unbounded memory usage
    private static final int MAX_HISTORY = 50;

    public UndoStack() {
        this.stack = new Stack<>();
    }

    /**
     * Push: Save a new action onto the top of the stack.
     * DSA: O(1)
     *
     * @param action The action to save.
     */
    public void push(Action action) {
        if (stack.size() >= MAX_HISTORY) {
            // Remove the oldest action from the bottom to stay within limit
            stack.remove(0);
        }
        stack.push(action);
    }

    /**
     * Pop: Remove and return the most recent action.
     * DSA: O(1) — top of stack.
     *
     * @return The last action, or null if stack is empty.
     */
    public Action pop() {
        if (isEmpty()) return null;
        return stack.pop();
    }

    /**
     * Peek: Look at the most recent action without removing it.
     * DSA: O(1)
     */
    public Action peek() {
        if (isEmpty()) return null;
        return stack.peek();
    }

    /**
     * Returns how many actions are currently saved.
     */
    public int size() {
        return stack.size();
    }

    /**
     * Returns true if there are no actions to undo.
     */
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    /**
     * Returns the full stack history as a list (most recent first).
     * Used to display undo history in the dashboard.
     */
    public List<Action> getHistory() {
        List<Action> history = new ArrayList<>(stack);
        // Reverse so most recent is first in the list
        java.util.Collections.reverse(history);
        return history;
    }
}
