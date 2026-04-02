package com.buzzbuild.utils;

import com.buzzbuild.models.Message;
import com.buzzbuild.structures.TrendingHeap.HashtagEntry;
import java.util.List;

/**
 * Utility class: All console display formatting lives here.
 * Keeps business logic classes clean and focused.
 *
 * Handles: banners, menus, tables, bars, dividers, alerts.
 */
public class ConsoleUI {

    // ─── ANSI Color codes for terminal color output ──────────────────────
    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String CYAN   = "\u001B[36m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED    = "\u001B[31m";
    public static final String BLUE   = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String WHITE  = "\u001B[37m";

    // ─── Dividers ─────────────────────────────────────────────────────────

    public static void printDivider() {
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + RESET);
    }

    public static void printThinDivider() {
        System.out.println("  ─────────────────────────────────────────────────────────────────");
    }

    // ─── Application Banner ───────────────────────────────────────────────

    public static void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║          📱  BUZZBUILD SYSTEM  v1.0                         ║");
        System.out.println("  ║          Social Media Hype Manager                          ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ─── Main Menu ────────────────────────────────────────────────────────

    public static void printMainMenu() {
        System.out.println();
        printDivider();
        System.out.println(BOLD + "  MAIN MENU" + RESET);
        printDivider();
        System.out.println("  " + CYAN + "1." + RESET + "  Add New Message");
        System.out.println("  " + CYAN + "2." + RESET + "  View Trending Hashtags");
        System.out.println("  " + CYAN + "3." + RESET + "  View Agency Queues");
        System.out.println("  " + CYAN + "4." + RESET + "  Process Next Message (mark In Progress / Done)");
        System.out.println("  " + CYAN + "5." + RESET + "  Undo Last Action");
        System.out.println("  " + CYAN + "6." + RESET + "  Analytics Dashboard");
        System.out.println("  " + CYAN + "7." + RESET + "  Search by Hashtag");
        System.out.println("  " + CYAN + "8." + RESET + "  Export Data to CSV");
        System.out.println("  " + CYAN + "9." + RESET + "  Load Sample Data");
        System.out.println("  " + RED  + "0." + RESET + "  Exit");
        printDivider();
        System.out.print(BOLD + "  Enter your choice: " + RESET);
    }

    // ─── Section Headers ──────────────────────────────────────────────────

    public static void printSectionHeader(String title) {
        System.out.println();
        printDivider();
        System.out.println(BOLD + "  " + title + RESET);
        printDivider();
    }

    // ─── Success / Error / Info Messages ─────────────────────────────────

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "  ✓  " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "  ✗  " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(YELLOW + "  →  " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println();
        System.out.println(RED + BOLD);
        System.out.println("  ╔══════════════════════════════════════╗");
        System.out.printf( "  ║  ⚠  ALERT: %-26s║%n", msg);
        System.out.println("  ╚══════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ─── Trending Hashtags Display ────────────────────────────────────────

    public static void printTrendingTable(List<HashtagEntry> trends) {
        if (trends.isEmpty()) {
            printInfo("No hashtags tracked yet. Add some messages first.");
            return;
        }

        // Find the max count to scale the bar chart
        int maxCount = trends.get(0).getCount();

        System.out.println();
        System.out.printf("  %-5s  %-22s  %-6s  %s%n", "Rank", "Hashtag", "Count", "Trend Bar");
        printThinDivider();

        int rank = 1;
        for (HashtagEntry entry : trends) {
            String bar = buildBar(entry.getCount(), maxCount, 25);
            String color = rank == 1 ? YELLOW + BOLD : rank <= 3 ? CYAN : RESET;
            System.out.printf("  %s%-5s  %-22s  %-6d  %s%s%n",
                    color,
                    "#" + rank,
                    entry.getHashtag(),
                    entry.getCount(),
                    bar,
                    RESET);
            rank++;
        }
        printThinDivider();
    }

    /**
     * Builds a text-based bar proportional to the max value.
     * e.g., count=8, max=10, width=20 → "████████████████░░░░"
     */
    private static String buildBar(int count, int max, int width) {
        if (max == 0) return "";
        int filled = (int) Math.round((double) count / max * width);
        int empty  = width - filled;
        return GREEN + "█".repeat(filled) + RESET + "░".repeat(empty);
    }

    // ─── Agency Queue Display ────────────────────────────────────────────

    public static void printAgencyQueueHeader(String agencyName, int size) {
        System.out.println();
        System.out.printf(CYAN + BOLD + "  🏢  %-30s" + RESET + "  [%d message%s]%n",
                agencyName, size, size == 1 ? "" : "s");
        printThinDivider();
    }

    public static void printMessageRow(Message msg) {
        String statusColor = switch (msg.getStatus()) {
            case "PENDING"     -> YELLOW;
            case "IN_PROGRESS" -> CYAN;
            case "DONE"        -> GREEN;
            default            -> RESET;
        };

        System.out.printf("  [%s] @%-15s | %s%-11s%s | %s%n",
                msg.getId(),
                msg.getUsername(),
                statusColor,
                msg.getStatus(),
                RESET,
                msg.getText().length() > 45
                        ? msg.getText().substring(0, 45) + "..."
                        : msg.getText());
        System.out.printf("           Hashtags: %-40s | Time: %s%n",
                msg.getHashtags().isEmpty() ? "(none)" : String.join(", ", msg.getHashtags()),
                msg.getFormattedTimestamp());
        System.out.println();
    }

    // ─── Undo Stack Display ───────────────────────────────────────────────

    public static void printUndoStatus(List<com.buzzbuild.structures.UndoStack.Action> history) {
        if (history.isEmpty()) {
            printInfo("Undo stack is empty — no actions to display.");
            return;
        }
        System.out.println();
        System.out.printf("  %-5s  %s%n", "Pos.", "Action");
        printThinDivider();
        int pos = 1;
        for (var action : history) {
            String marker = pos == 1 ? GREEN + " ← top (next undo)" + RESET : "";
            System.out.printf("  %-5d  %s%s%n", pos, action, marker);
            pos++;
        }
        printThinDivider();
    }

    // ─── Analytics Dashboard ──────────────────────────────────────────────

    public static void printDashboardStat(String label, String value) {
        System.out.printf("  %-35s  %s%s%s%n", label, CYAN + BOLD, value, RESET);
    }

    public static void printAgencyLoadBar(String name, int messages, int maxMessages) {
        String bar = buildBar(messages, Math.max(maxMessages, 1), 20);
        System.out.printf("  %-25s  %s  %d msg%n", name, bar, messages);
    }
}
