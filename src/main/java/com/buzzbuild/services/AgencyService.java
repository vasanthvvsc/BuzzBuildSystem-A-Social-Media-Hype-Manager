package com.buzzbuild.services;

import com.buzzbuild.models.Agency;
import com.buzzbuild.models.Message;
import com.buzzbuild.structures.MessageQueue;
import com.buzzbuild.utils.ConsoleUI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class: Manages all PR agencies, their queues,
 * and message routing logic.
 *
 * DSA used:
 *  - MessageQueue (LinkedList Queue) : FIFO queue per agency
 *  - HashMap                         : agency name → queue lookup
 *
 * Routing strategy: Round-robin — distributes messages evenly
 * across all agencies in order.
 */
public class AgencyService {

    // Map of agency name → their MessageQueue
    // DSA: HashMap for O(1) lookup of any agency's queue by name
    private HashMap<String, MessageQueue> agencyQueues;

    // List of Agency metadata objects (for stats)
    private List<Agency> agencies;

    // Round-robin index: tracks which agency gets the next message
    private int roundRobinIndex;

    public AgencyService() {
        this.agencyQueues    = new HashMap<>();
        this.agencies        = new ArrayList<>();
        this.roundRobinIndex = 0;

        // Initialize the 3 default agencies
        addAgency("SportsSphere PR");
        addAgency("HypeHaus Agency");
        addAgency("TrendTrackers Ltd");
    }

    /**
     * Register a new PR agency in the system.
     *
     * @param name The agency name
     */
    public void addAgency(String name) {
        agencies.add(new Agency(name));
        agencyQueues.put(name, new MessageQueue(name));
    }

    /**
     * Assign a message to the next agency in round-robin order.
     *
     * Round-robin: each new message goes to the next agency in sequence.
     * MSG001 → SportsSphere PR
     * MSG002 → HypeHaus Agency
     * MSG003 → TrendTrackers Ltd
     * MSG004 → SportsSphere PR (wraps around)
     *
     * DSA: Queue enqueue() → O(1)
     *
     * @param message The message to assign
     * @return The name of the assigned agency
     */
    public String assignMessage(Message message) {
        Agency agency = agencies.get(roundRobinIndex);
        String agencyName = agency.getName();

        // Enqueue into that agency's MessageQueue
        agencyQueues.get(agencyName).enqueue(message);
        agency.incrementReceived();

        // Advance the round-robin index (wraps around using modulo)
        roundRobinIndex = (roundRobinIndex + 1) % agencies.size();

        return agencyName;
    }

    /**
     * Process the next PENDING message in an agency's queue.
     * Changes status from PENDING → IN_PROGRESS or IN_PROGRESS → DONE.
     *
     * DSA: Queue peek() → O(1), dequeue for DONE messages
     *
     * @param agencyName The name of the agency
     * @param messageService Reference needed to save undo action
     * @return The processed message, or null if queue is empty
     */
    public Message processNextMessage(String agencyName, MessageService messageService) {
        MessageQueue queue = agencyQueues.get(agencyName);
        if (queue == null || queue.isEmpty()) {
            ConsoleUI.printError("No messages in " + agencyName + "'s queue.");
            return null;
        }

        Message msg = queue.peek();
        String previousStatus = msg.getStatus();

        if (msg.getStatus().equals("PENDING")) {
            msg.setStatus("IN_PROGRESS");
            ConsoleUI.printSuccess(msg.getId() + " marked as IN_PROGRESS.");
        } else if (msg.getStatus().equals("IN_PROGRESS")) {
            msg.setStatus("DONE");
            queue.dequeue(); // Remove from queue when done
            Agency agency = getAgencyByName(agencyName);
            if (agency != null) agency.incrementCompleted();
            ConsoleUI.printSuccess(msg.getId() + " marked as DONE and removed from queue.");
        } else {
            ConsoleUI.printInfo("Message is already DONE.");
            return msg;
        }

        // Save undo action for this status change
        if (messageService != null) {
            messageService.saveStatusChangeAction(msg.getId(), agencyName, previousStatus);
        }

        return msg;
    }

    /**
     * Remove a specific message from a specific agency's queue (used for undo).
     *
     * @param messageId  e.g., "MSG003"
     * @param agencyName e.g., "SportsSphere PR"
     * @return The removed message, or null if not found
     */
    public Message removeMessageFromAgency(String messageId, String agencyName) {
        MessageQueue queue = agencyQueues.get(agencyName);
        if (queue == null) return null;
        return queue.removeById(messageId);
    }

    /**
     * Display all messages in a specific agency's queue.
     */
    public void displayAgencyQueue(String agencyName) {
        MessageQueue queue = agencyQueues.get(agencyName);
        if (queue == null) {
            ConsoleUI.printError("Agency '" + agencyName + "' not found.");
            return;
        }

        ConsoleUI.printAgencyQueueHeader(agencyName, queue.size());

        if (queue.isEmpty()) {
            ConsoleUI.printInfo("  Queue is empty.");
            return;
        }

        for (Message msg : queue.getAllMessages()) {
            ConsoleUI.printMessageRow(msg);
        }
    }

    /**
     * Display ALL agency queues.
     */
    public void displayAllQueues() {
        for (Agency agency : agencies) {
            displayAgencyQueue(agency.getName());
        }
    }

    /**
     * Decrement an agency's received count (used for undo).
     */
    public void decrementAgencyCount(String agencyName) {
        Agency agency = getAgencyByName(agencyName);
        if (agency != null) agency.decrementReceived();
        // Also adjust round-robin index back
        roundRobinIndex = (roundRobinIndex - 1 + agencies.size()) % agencies.size();
    }

    /**
     * Get a list of all agencies.
     */
    public List<Agency> getAllAgencies() {
        return agencies;
    }

    /**
     * Get the queue for a specific agency.
     */
    public MessageQueue getQueue(String agencyName) {
        return agencyQueues.get(agencyName);
    }

    /**
     * Get all agency queues map.
     */
    public Map<String, MessageQueue> getAllQueues() {
        return agencyQueues;
    }

    /**
     * Find agency object by name.
     * DSA: O(n) scan of agencies list (small list, fine for this use case)
     */
    private Agency getAgencyByName(String name) {
        for (Agency a : agencies) {
            if (a.getName().equals(name)) return a;
        }
        return null;
    }

    /**
     * Get total messages across all queues (currently pending/in-progress).
     */
    public int getTotalQueuedMessages() {
        int total = 0;
        for (MessageQueue q : agencyQueues.values()) {
            total += q.size();
        }
        return total;
    }
}
