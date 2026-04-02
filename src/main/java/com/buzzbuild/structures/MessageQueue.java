package com.buzzbuild.structures;

import com.buzzbuild.models.Message;
import java.util.LinkedList;
import java.util.Iterator;

/**
 * ─────────────────────────────────────────────────────────────────
 * DSA: QUEUE (implemented using LinkedList)
 * ─────────────────────────────────────────────────────────────────
 * Purpose  : Each PR agency has one MessageQueue — messages are
 *            processed in the order they arrived (First In, First Out).
 *
 * Why LinkedList as Queue:
 *   - addLast()    = enqueue  → O(1)  (tail pointer)
 *   - removeFirst()= dequeue  → O(1)  (head pointer)
 *   - No shifting needed unlike ArrayList
 *
 * Real-world analogy: A customer support ticket system — the first
 * ticket submitted is the first one resolved.
 * ─────────────────────────────────────────────────────────────────
 */
public class MessageQueue {

    // LinkedList used as a Queue: addLast (enqueue) + removeFirst (dequeue)
    private LinkedList<Message> queue;

    // Name of the agency that owns this queue (for display)
    private String agencyName;

    public MessageQueue(String agencyName) {
        this.queue = new LinkedList<>();
        this.agencyName = agencyName;
    }

    /**
     * Enqueue: Add a message to the BACK of the queue.
     * DSA: O(1) — LinkedList maintains a tail reference.
     *
     * @param message The incoming social media message.
     */
    public void enqueue(Message message) {
        queue.addLast(message);
    }

    /**
     * Dequeue: Remove and return the message at the FRONT of the queue.
     * DSA: O(1) — LinkedList maintains a head reference.
     *
     * @return The oldest unprocessed message, or null if empty.
     */
    public Message dequeue() {
        if (isEmpty()) return null;
        return queue.removeFirst();
    }

    /**
     * Peek at the front message without removing it.
     * DSA: O(1)
     */
    public Message peek() {
        return queue.peekFirst();
    }

    /**
     * Remove a specific message by ID (used for undo).
     * DSA: O(n) — must scan the list.
     *
     * @param messageId e.g., "MSG003"
     * @return the removed message, or null if not found
     */
    public Message removeById(String messageId) {
        Iterator<Message> iter = queue.iterator();
        while (iter.hasNext()) {
            Message msg = iter.next();
            if (msg.getId().equals(messageId)) {
                iter.remove();
                return msg;
            }
        }
        return null;
    }

    /**
     * Returns all messages currently in the queue (for display).
     * Returns a copy to avoid direct modification.
     */
    public LinkedList<Message> getAllMessages() {
        return new LinkedList<>(queue);
    }

    /**
     * How many messages are currently in this queue.
     */
    public int size() {
        return queue.size();
    }

    /**
     * Returns true if this queue has no messages.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public String getAgencyName() {
        return agencyName;
    }
}
