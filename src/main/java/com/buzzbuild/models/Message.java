package com.buzzbuild.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

/**
 * Model class representing a single incoming social media message.
 * Each message has a unique ID, source user, text content, timestamp,
 * and a list of extracted hashtags.
 */
public class Message {

    // Unique message identifier (e.g., MSG001)
    private String id;

    // The username/source who posted this message
    private String username;

    // The full text of the message
    private String text;

    // Auto-generated timestamp when message was received
    private LocalDateTime timestamp;

    // Processing status: PENDING, IN_PROGRESS, DONE
    private String status;

    // List of hashtags extracted from the message text
    private List<String> hashtags;

    // Name of the agency this message was assigned to
    private String assignedAgency;

    // Static counter to auto-generate unique IDs
    private static int counter = 1;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");

    /**
     * Constructor: creates a new Message and auto-assigns an ID and timestamp.
     */
    public Message(String username, String text) {
        this.id = String.format("MSG%03d", counter++);
        this.username = username;
        this.text = text;
        this.timestamp = LocalDateTime.now();
        this.status = "PENDING";
        this.hashtags = new ArrayList<>();
        this.assignedAgency = "Unassigned";
    }

    // ─── Getters and Setters ───────────────────────────────────────────────

    public String getId()                        { return id; }
    public String getUsername()                  { return username; }
    public String getText()                      { return text; }
    public LocalDateTime getTimestamp()          { return timestamp; }
    public String getStatus()                    { return status; }
    public List<String> getHashtags()            { return hashtags; }
    public String getAssignedAgency()            { return assignedAgency; }

    public void setStatus(String status)         { this.status = status; }
    public void setHashtags(List<String> tags)   { this.hashtags = tags; }
    public void setAssignedAgency(String agency) { this.assignedAgency = agency; }

    /**
     * Returns a formatted string of the timestamp.
     */
    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    /**
     * Short summary of the message for display in queues/dashboards.
     */
    @Override
    public String toString() {
        String shortText = text.length() > 45 ? text.substring(0, 45) + "..." : text;
        return String.format("[%s] @%-15s | %-48s | %-11s | %s",
                id, username, shortText, status, assignedAgency);
    }

    /**
     * Resets the ID counter (useful for testing).
     */
    public static void resetCounter() {
        counter = 1;
    }
}
