package com.buzzbuild.services;

import com.buzzbuild.models.Message;
import com.buzzbuild.structures.HashTable;
import com.buzzbuild.structures.UndoStack;
import com.buzzbuild.utils.ConsoleUI;
import com.buzzbuild.utils.HashtagParser;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Service class: Handles all operations related to creating,
 * storing, and parsing incoming social media messages.
 *
 * DSA used:
 *  - LinkedList     : stores all messages in insertion order
 *  - HashTable      : updates hashtag frequency counts
 *  - UndoStack      : saves assignment actions for undo
 */
public class MessageService {

    // Master list of all messages received (LinkedList for O(1) append)
    private LinkedList<Message> allMessages;

    // Shared DSA structures (injected via constructor)
    private HashTable hashTable;
    private UndoStack undoStack;
    private AgencyService agencyService;

    // Alert threshold: warn when a hashtag reaches this many mentions
    private static final int ALERT_THRESHOLD = 5;

    public MessageService(HashTable hashTable, UndoStack undoStack, AgencyService agencyService) {
        this.allMessages   = new LinkedList<>();
        this.hashTable     = hashTable;
        this.undoStack     = undoStack;
        this.agencyService = agencyService;
    }

    /**
     * Main entry point: adds a new message to the system.
     *
     * Steps:
     *  1. Create Message object with auto ID + timestamp
     *  2. Parse hashtags from text
     *  3. Update frequency counts in HashTable
     *  4. Assign to a PR agency via AgencyService
     *  5. Save action to UndoStack
     *  6. Check alert thresholds
     *
     * @param username  Who posted the message
     * @param text      The message content
     * @return The created Message object
     */
    public Message addMessage(String username, String text) {
        // Step 1: Create message
        Message msg = new Message(username, text);

        // Step 2: Parse hashtags
        List<String> hashtags = HashtagParser.extractHashtags(text);
        msg.setHashtags(hashtags);

        // Step 3: Update HashTable frequency counts
        for (String tag : hashtags) {
            hashTable.increment(tag);
        }

        // Step 4: Assign to agency via round-robin
        String assignedAgency = agencyService.assignMessage(msg);
        msg.setAssignedAgency(assignedAgency);

        // Step 5: Store in master list
        allMessages.addLast(msg);

        // Step 6: Push to undo stack
        UndoStack.Action action = new UndoStack.Action(
                UndoStack.Action.Type.MESSAGE_ASSIGNED,
                msg.getId(),
                assignedAgency,
                hashtags
        );
        undoStack.push(action);

        // Step 7: Print confirmation
        System.out.println();
        ConsoleUI.printSuccess("Message [" + msg.getId() + "] received at " + msg.getFormattedTimestamp());
        if (hashtags.isEmpty()) {
            ConsoleUI.printInfo("No hashtags found in this message.");
        } else {
            ConsoleUI.printInfo("Hashtags found: " + String.join(", ", hashtags));
            // Print updated counts
            for (String tag : hashtags) {
                int count = hashTable.getCount(tag);
                ConsoleUI.printInfo("Frequency updated: " + tag + " → " + count);
                // Step 8: Threshold alert
                if (count >= ALERT_THRESHOLD && count % ALERT_THRESHOLD == 0) {
                    ConsoleUI.printWarning(tag + " has reached " + count + " mentions!");
                }
            }
        }
        ConsoleUI.printSuccess("Assigned to: " + assignedAgency);
        ConsoleUI.printInfo("Action saved to Undo Stack (depth: " + undoStack.size() + ")");

        return msg;
    }

    /**
     * Undo the last message assignment:
     *  - Removes message from its agency's queue
     *  - Decrements hashtag counts in HashTable
     *  - Removes message from master list
     *
     * @return The undone action description, or null if nothing to undo
     */
    public String undoLastAssignment() {
        UndoStack.Action action = undoStack.pop();
        if (action == null) {
            ConsoleUI.printError("Nothing to undo — stack is empty.");
            return null;
        }

        if (action.getType() == UndoStack.Action.Type.MESSAGE_ASSIGNED) {
            // Remove from agency queue
            Message removed = agencyService.removeMessageFromAgency(
                    action.getMessageId(), action.getAgencyName());

            // Decrement hashtag counts
            for (String tag : action.getHashtags()) {
                hashTable.decrement(tag);
            }

            // Remove from master list
            allMessages.removeIf(m -> m.getId().equals(action.getMessageId()));

            // Update agency stats
            agencyService.decrementAgencyCount(action.getAgencyName());

            ConsoleUI.printSuccess("Undone: " + action);
            if (removed != null) {
                ConsoleUI.printInfo("Removed " + action.getMessageId() + " from " + action.getAgencyName());
                for (String tag : action.getHashtags()) {
                    ConsoleUI.printInfo(tag + " count: " + (hashTable.getCount(tag) + 1)
                            + " → " + hashTable.getCount(tag));
                }
            }
            return action.toString();

        } else if (action.getType() == UndoStack.Action.Type.MESSAGE_PROCESSED) {
            // Revert status change
            Message msg = findById(action.getMessageId());
            if (msg != null) {
                String currentStatus = msg.getStatus();
                msg.setStatus(action.getPreviousStatus());
                ConsoleUI.printSuccess("Undone: " + action);
                ConsoleUI.printInfo(action.getMessageId() + " status: "
                        + currentStatus + " → " + action.getPreviousStatus());
            }
            return action.toString();
        }

        return null;
    }

    /**
     * Find a message by its ID.
     * DSA: O(n) linear scan through LinkedList.
     */
    public Message findById(String messageId) {
        for (Message msg : allMessages) {
            if (msg.getId().equals(messageId)) return msg;
        }
        return null;
    }

    /**
     * Find all messages containing a specific hashtag.
     * DSA: O(n) linear scan.
     *
     * @param hashtag e.g., "#messi"
     */
    public List<Message> findByHashtag(String hashtag) {
        List<Message> results = new ArrayList<>();
        String normalized = HashtagParser.normalize(hashtag);
        for (Message msg : allMessages) {
            if (msg.getHashtags().contains(normalized)) {
                results.add(msg);
            }
        }
        return results;
    }

    /**
     * Returns all messages in the system.
     */
    public LinkedList<Message> getAllMessages() {
        return allMessages;
    }

    /**
     * Total number of messages received.
     */
    public int getTotalMessages() {
        return allMessages.size();
    }

    /**
     * Find the most active user (most messages posted).
     */
    public String getMostActiveUser() {
        java.util.HashMap<String, Integer> userCount = new java.util.HashMap<>();
        for (Message msg : allMessages) {
            userCount.merge(msg.getUsername(), 1, Integer::sum);
        }
        return userCount.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("N/A");
    }

    /**
     * Save the undo action for a status change (called by AgencyService).
     */
    public void saveStatusChangeAction(String messageId, String agencyName, String previousStatus) {
        UndoStack.Action action = new UndoStack.Action(
                UndoStack.Action.Type.MESSAGE_PROCESSED,
                messageId, agencyName, previousStatus);
        undoStack.push(action);
    }
}
