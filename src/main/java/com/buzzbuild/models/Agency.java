package com.buzzbuild.models;

/**
 * Model class representing a PR Agency.
 * Each agency has a name and its own message queue (handled by AgencyService).
 * This class stores only the agency's identity and stats.
 */
public class Agency {

    private String name;

    // Total messages ever received by this agency (for analytics)
    private int totalReceived;

    // Total messages marked as DONE
    private int totalCompleted;

    /**
     * Constructor: create an agency with the given name.
     */
    public Agency(String name) {
        this.name = name;
        this.totalReceived = 0;
        this.totalCompleted = 0;
    }

    // ─── Getters ──────────────────────────────────────────────────────────

    public String getName()          { return name; }
    public int getTotalReceived()    { return totalReceived; }
    public int getTotalCompleted()   { return totalCompleted; }

    /**
     * Increments the received counter when a message is assigned.
     */
    public void incrementReceived()  { totalReceived++; }

    /**
     * Increments the completed counter when a message is marked DONE.
     */
    public void incrementCompleted() { totalCompleted++; }

    /**
     * Decrements received count (used during undo).
     */
    public void decrementReceived()  {
        if (totalReceived > 0) totalReceived--;
    }

    @Override
    public String toString() {
        return String.format("%-25s | Received: %3d | Completed: %3d",
                name, totalReceived, totalCompleted);
    }
}
