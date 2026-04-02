package com.buzzbuild.services;

import com.buzzbuild.models.Agency;
import com.buzzbuild.models.Message;
import com.buzzbuild.structures.HashTable;
import com.buzzbuild.structures.TrendingHeap;
import com.buzzbuild.structures.TrendingHeap.HashtagEntry;
import com.buzzbuild.structures.UndoStack;
import com.buzzbuild.utils.ConsoleUI;

import java.util.List;

/**
 * Service class: Handles all trend analysis, ranking, and
 * analytics dashboard display.
 *
 * DSA used:
 *  - TrendingHeap (PriorityQueue Max Heap) : rank top hashtags
 *  - HashTable                              : frequency lookup
 *  - Sorting                                : agency load comparison
 */
public class TrendService {

    private HashTable hashTable;
    private AgencyService agencyService;
    private MessageService messageService;
    private UndoStack undoStack;

    // Default number of top trends to display
    private static final int DEFAULT_TOP_N = 10;

    public TrendService(HashTable hashTable, AgencyService agencyService,
                        MessageService messageService, UndoStack undoStack) {
        this.hashTable      = hashTable;
        this.agencyService  = agencyService;
        this.messageService = messageService;
        this.undoStack      = undoStack;
    }

    /**
     * Display the top N trending hashtags using Max Heap.
     * DSA: PriorityQueue poll() → O(log n) per extraction
     *
     * @param topN How many top hashtags to show
     */
    public void displayTopTrending(int topN) {
        ConsoleUI.printSectionHeader("TOP TRENDING HASHTAGS");

        if (hashTable.isEmpty()) {
            ConsoleUI.printInfo("No hashtags tracked yet. Add some messages first.");
            return;
        }

        List<HashtagEntry> trends = TrendingHeap.getTopTrending(hashTable, topN);
        ConsoleUI.printTrendingTable(trends);

        System.out.printf("%n  Showing top %d of %d unique hashtags tracked.%n",
                Math.min(topN, trends.size()), hashTable.size());
    }

    /**
     * Display all hashtags sorted by frequency.
     */
    public void displayAllTrending() {
        displayTopTrending(Integer.MAX_VALUE);
    }

    /**
     * Search for messages containing a specific hashtag.
     * DSA: O(n) scan through all messages.
     *
     * @param hashtag The hashtag to search for (with or without #)
     */
    public void searchByHashtag(String hashtag) {
        ConsoleUI.printSectionHeader("SEARCH RESULTS: " + hashtag.toUpperCase());

        List<Message> results = messageService.findByHashtag(hashtag);

        if (results.isEmpty()) {
            ConsoleUI.printInfo("No messages found containing: " + hashtag);
            return;
        }

        ConsoleUI.printInfo("Found " + results.size() + " message(s):");
        System.out.println();

        for (Message msg : results) {
            ConsoleUI.printMessageRow(msg);
        }

        // Also show the hashtag's frequency
        String normalized = com.buzzbuild.utils.HashtagParser.normalize(hashtag);
        int freq = hashTable.getCount(normalized);
        System.out.printf("  Total frequency of %s: %s%d%s mentions%n",
                normalized, ConsoleUI.CYAN + ConsoleUI.BOLD, freq, ConsoleUI.RESET);
    }

    /**
     * Display the full analytics dashboard.
     *
     * Shows:
     *  - Overall message stats
     *  - Top 5 hashtags
     *  - Agency load comparison (sorted by load)
     *  - Undo stack status
     */
    public void displayDashboard() {
        ConsoleUI.printSectionHeader("ANALYTICS DASHBOARD");

        // ── Overall Stats ──────────────────────────────────────────────
        System.out.println(ConsoleUI.BOLD + "  Overall Stats" + ConsoleUI.RESET);
        ConsoleUI.printThinDivider();

        ConsoleUI.printDashboardStat("Total messages received", String.valueOf(messageService.getTotalMessages()));
        ConsoleUI.printDashboardStat("Unique hashtags tracked", String.valueOf(hashTable.size()));
        ConsoleUI.printDashboardStat("Messages in agency queues", String.valueOf(agencyService.getTotalQueuedMessages()));
        ConsoleUI.printDashboardStat("Most active user", "@" + messageService.getMostActiveUser());
        ConsoleUI.printDashboardStat("Undo actions available", String.valueOf(undoStack.size()));

        if (!hashTable.isEmpty()) {
            List<HashtagEntry> top = TrendingHeap.getTopTrending(hashTable, 1);
            if (!top.isEmpty()) {
                ConsoleUI.printDashboardStat("Hottest hashtag",
                        top.get(0).getHashtag() + " (" + top.get(0).getCount() + " mentions)");
            }
        }

        System.out.println();

        // ── Top 5 Hashtags ─────────────────────────────────────────────
        System.out.println(ConsoleUI.BOLD + "  Top 5 Trending Hashtags" + ConsoleUI.RESET);
        ConsoleUI.printThinDivider();

        if (hashTable.isEmpty()) {
            ConsoleUI.printInfo("No hashtags yet.");
        } else {
            List<HashtagEntry> top5 = TrendingHeap.getTopTrending(hashTable, 5);
            ConsoleUI.printTrendingTable(top5);
        }

        System.out.println();

        // ── Agency Load ────────────────────────────────────────────────
        System.out.println(ConsoleUI.BOLD + "  Agency Load (current queue sizes)" + ConsoleUI.RESET);
        ConsoleUI.printThinDivider();

        List<Agency> agencies = agencyService.getAllAgencies();

        // Sort agencies by queue size descending (Sorting DSA)
        agencies.sort((a, b) -> {
            int sizeA = agencyService.getQueue(a.getName()) != null
                    ? agencyService.getQueue(a.getName()).size() : 0;
            int sizeB = agencyService.getQueue(b.getName()) != null
                    ? agencyService.getQueue(b.getName()).size() : 0;
            return Integer.compare(sizeB, sizeA);
        });

        int maxLoad = agencies.stream()
                .mapToInt(a -> agencyService.getQueue(a.getName()) != null
                        ? agencyService.getQueue(a.getName()).size() : 0)
                .max()
                .orElse(1);

        for (Agency agency : agencies) {
            int load = agencyService.getQueue(agency.getName()) != null
                    ? agencyService.getQueue(agency.getName()).size() : 0;
            ConsoleUI.printAgencyLoadBar(agency.getName(), load, maxLoad);
            System.out.printf("       Total received: %d | Completed: %d%n",
                    agency.getTotalReceived(), agency.getTotalCompleted());
        }

        System.out.println();

        // ── Undo History ───────────────────────────────────────────────
        System.out.println(ConsoleUI.BOLD + "  Undo Stack History (most recent first)" + ConsoleUI.RESET);
        ConsoleUI.printThinDivider();
        ConsoleUI.printUndoStatus(undoStack.getHistory());
    }
}
