package com.buzzbuild;

import com.buzzbuild.models.Agency;
import com.buzzbuild.services.AgencyService;
import com.buzzbuild.services.ExportService;
import com.buzzbuild.services.MessageService;
import com.buzzbuild.services.TrendService;
import com.buzzbuild.structures.HashTable;
import com.buzzbuild.structures.UndoStack;
import com.buzzbuild.utils.ConsoleUI;
import com.buzzbuild.utils.HashtagParser;

import java.util.List;
import java.util.Scanner;

/**
 * ═══════════════════════════════════════════════════════════════════
 * BuzzBuildSystem — Main Entry Point
 * ═══════════════════════════════════════════════════════════════════
 * This class wires all services and structures together, then runs
 * the interactive menu loop.
 *
 * Architecture (dependency chain):
 *   HashTable + UndoStack
 *      └→ AgencyService (needs them for queues)
 *          └→ MessageService (needs all three above)
 *              └→ TrendService (needs all)
 *                  └→ ExportService (needs message + hash)
 * ═══════════════════════════════════════════════════════════════════
 */
public class Main {

    public static void main(String[] args) {

        // ── Initialize DSA Structures ──────────────────────────────────
        HashTable hashTable = new HashTable();
        UndoStack undoStack = new UndoStack();

        // ── Initialize Services (dependency order matters) ────────────
        AgencyService agencyService = new AgencyService();
        MessageService messageService = new MessageService(hashTable, undoStack, agencyService);
        TrendService trendService = new TrendService(hashTable, agencyService, messageService, undoStack);
        ExportService exportService = new ExportService(messageService, hashTable);

        // ── Scanner for user input ─────────────────────────────────────
        Scanner scanner = new Scanner(System.in);

        // ── Print welcome banner ───────────────────────────────────────
        ConsoleUI.printBanner();
        ConsoleUI.printInfo("System initialized. 3 agencies ready.");
        ConsoleUI.printInfo("Type '9' to load sample data and see a demo.");

        // ═══════════════════════════════════════════════════════════════
        // MAIN MENU LOOP
        // ═══════════════════════════════════════════════════════════════
        boolean running = true;
        while (running) {
            ConsoleUI.printMainMenu();

            String input = scanner.nextLine().trim();

            switch (input) {

                // ── Option 1: Add a New Message ────────────────────────
                case "1" -> {
                    ConsoleUI.printSectionHeader("ADD NEW MESSAGE");
                    System.out.print("  Enter username  : ");
                    String username = scanner.nextLine().trim();
                    if (username.isEmpty()) {
                        ConsoleUI.printError("Username cannot be empty.");
                        break;
                    }
                    System.out.print("  Enter message   : ");
                    String text = scanner.nextLine().trim();
                    if (text.isEmpty()) {
                        ConsoleUI.printError("Message text cannot be empty.");
                        break;
                    }
                    messageService.addMessage(username, text);
                }

                // ── Option 2: View Trending Hashtags ───────────────────
                case "2" -> {
                    System.out.print("\n  How many top hashtags to show? (press Enter for top 10): ");
                    String topNInput = scanner.nextLine().trim();
                    int topN;
                    try {
                        topN = topNInput.isEmpty() ? 10 : Integer.parseInt(topNInput);
                        if (topN <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        ConsoleUI.printError("Invalid number. Showing top 10.");
                        topN = 10;
                    }
                    trendService.displayTopTrending(topN);
                }

                // ── Option 3: View Agency Queues ───────────────────────
                case "3" -> {
                    ConsoleUI.printSectionHeader("AGENCY QUEUES");
                    System.out.println("  a) View all agencies");
                    List<Agency> agencies = agencyService.getAllAgencies();
                    for (int i = 0; i < agencies.size(); i++) {
                        System.out.printf("  %d) %s%n", i + 1, agencies.get(i).getName());
                    }
                    System.out.print("\n  Enter choice (a or 1-" + agencies.size() + "): ");
                    String qChoice = scanner.nextLine().trim();

                    if (qChoice.equalsIgnoreCase("a")) {
                        agencyService.displayAllQueues();
                    } else {
                        try {
                            int idx = Integer.parseInt(qChoice) - 1;
                            if (idx >= 0 && idx < agencies.size()) {
                                agencyService.displayAgencyQueue(agencies.get(idx).getName());
                            } else {
                                ConsoleUI.printError("Invalid choice.");
                            }
                        } catch (NumberFormatException e) {
                            ConsoleUI.printError("Invalid input.");
                        }
                    }
                }

                // ── Option 4: Process Next Message ─────────────────────
                case "4" -> {
                    ConsoleUI.printSectionHeader("PROCESS NEXT MESSAGE");
                    List<Agency> agencies = agencyService.getAllAgencies();
                    for (int i = 0; i < agencies.size(); i++) {
                        int qSize = agencyService.getQueue(agencies.get(i).getName()).size();
                        System.out.printf("  %d) %-25s [%d pending]%n",
                                i + 1, agencies.get(i).getName(), qSize);
                    }
                    System.out.print("\n  Select agency (1-" + agencies.size() + "): ");
                    String pChoice = scanner.nextLine().trim();
                    try {
                        int idx = Integer.parseInt(pChoice) - 1;
                        if (idx >= 0 && idx < agencies.size()) {
                            agencyService.processNextMessage(
                                    agencies.get(idx).getName(), messageService);
                        } else {
                            ConsoleUI.printError("Invalid choice.");
                        }
                    } catch (NumberFormatException e) {
                        ConsoleUI.printError("Invalid input. Please enter a number.");
                    }
                }

                // ── Option 5: Undo Last Action ─────────────────────────
                case "5" -> {
                    ConsoleUI.printSectionHeader("UNDO LAST ACTION");
                    if (undoStack.isEmpty()) {
                        ConsoleUI.printError("Nothing to undo — the undo stack is empty.");
                    } else {
                        ConsoleUI.printInfo("Last action: " + undoStack.peek());
                        System.out.print("  Confirm undo? (y/n): ");
                        String confirm = scanner.nextLine().trim();
                        if (confirm.equalsIgnoreCase("y")) {
                            messageService.undoLastAssignment();
                        } else {
                            ConsoleUI.printInfo("Undo cancelled.");
                        }
                    }
                }

                // ── Option 6: Analytics Dashboard ─────────────────────
                case "6" -> trendService.displayDashboard();

                // ── Option 7: Search by Hashtag ────────────────────────
                case "7" -> {
                    ConsoleUI.printSectionHeader("SEARCH BY HASHTAG");
                    System.out.print("  Enter hashtag to search (e.g., #Messi or Messi): ");
                    String searchTag = scanner.nextLine().trim();
                    if (searchTag.isEmpty()) {
                        ConsoleUI.printError("Please enter a hashtag.");
                    } else {
                        trendService.searchByHashtag(searchTag);
                    }
                }

                // ── Option 8: Export to CSV ────────────────────────────
                case "8" -> {
                    if (messageService.getTotalMessages() == 0) {
                        ConsoleUI.printError("No data to export yet. Add some messages first.");
                    } else {
                        exportService.exportAll();
                    }
                }

                // ── Option 9: Load Sample Data ─────────────────────────
                case "9" -> {
                    ConsoleUI.printSectionHeader("LOADING SAMPLE DATA");
                    ConsoleUI.printInfo("Simulating 8 incoming social media messages...");
                    System.out.println();

                    loadSampleData(messageService);

                    ConsoleUI.printSuccess("Sample data loaded! Try options 2, 3, and 6 now.");
                }

                // ── Option 0: Exit ─────────────────────────────────────
                case "0" -> {
                    ConsoleUI.printDivider();
                    System.out.println(ConsoleUI.CYAN + ConsoleUI.BOLD
                            + "  Thank you for using BuzzBuildSystem! Goodbye." + ConsoleUI.RESET);
                    ConsoleUI.printDivider();
                    running = false;
                }

                // ── Invalid Input ───────────────────────────────────────
                default -> ConsoleUI.printError("Invalid choice '" + input + "'. Please enter 0-9.");
            }
        }

        scanner.close();
    }

    /**
     * Loads sample messages to demonstrate all features.
     * These match the sample inputs from the problem statement.
     */
    private static void loadSampleData(MessageService messageService) {
        String[][] samples = {
            {"FootballFan99",  "#Messi scores again! Unbelievable goal! #WorldCup2026"},
            {"CricketKing",    "#Kohli smashes a century! #Cricket is life!"},
            {"SportsBuzz",     "#Messi and #Kohli both trending! #WorldCup2026 fever!"},
            {"TrendWatcher",   "#WorldCup2026 will be the biggest event ever! #Football"},
            {"HypeQueen",      "Nobody beats #Messi in the #WorldCup2026 era!"},
            {"ViralVibe",      "#Cricket fever is real! #Kohli leading from the front!"},
            {"BuzzAgent",      "#IPL is back! #Cricket fans unite! #Kohli or bust"},
            {"SportAlert",     "#Messi breaks another record. Legend! #Football #WorldCup2026"}
        };

        for (String[] msg : samples) {
            messageService.addMessage(msg[0], msg[1]);
            // Small pause for readability
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }
    }
}
