package com.buzzbuild.services;

import com.buzzbuild.models.Message;
import com.buzzbuild.structures.HashTable;
import com.buzzbuild.structures.TrendingHeap;
import com.buzzbuild.structures.TrendingHeap.HashtagEntry;
import com.buzzbuild.utils.ConsoleUI;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service class: Exports system data to CSV files.
 *
 * Extension feature — demonstrates file I/O alongside DSA.
 *
 * Produces two CSV files:
 *  1. buzzbuild_messages.csv  — all messages with metadata
 *  2. buzzbuild_trends.csv    — all hashtags sorted by frequency
 */
public class ExportService {

    private MessageService messageService;
    private HashTable hashTable;

    private static final DateTimeFormatter FILE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public ExportService(MessageService messageService, HashTable hashTable) {
        this.messageService = messageService;
        this.hashTable      = hashTable;
    }

    /**
     * Export all messages to a CSV file.
     *
     * @return The filename written, or null on error
     */
    public String exportMessages() {
        String filename = "buzzbuild_messages_"
                + LocalDateTime.now().format(FILE_FORMATTER) + ".csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write CSV header
            writer.println("MessageID,Username,Text,Hashtags,Status,AssignedAgency,Timestamp");

            for (Message msg : messageService.getAllMessages()) {
                // Escape commas in text by wrapping in quotes
                String safeText = "\"" + msg.getText().replace("\"", "\"\"") + "\"";
                String hashtags = String.join("|", msg.getHashtags());

                writer.printf("%s,%s,%s,%s,%s,%s,%s%n",
                        msg.getId(),
                        msg.getUsername(),
                        safeText,
                        hashtags,
                        msg.getStatus(),
                        msg.getAssignedAgency(),
                        msg.getFormattedTimestamp());
            }

            ConsoleUI.printSuccess("Messages exported to: " + filename);
            ConsoleUI.printInfo(messageService.getTotalMessages() + " records written.");
            return filename;

        } catch (IOException e) {
            ConsoleUI.printError("Failed to export messages: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export all hashtag frequencies to a CSV file.
     *
     * @return The filename written, or null on error
     */
    public String exportTrends() {
        String filename = "buzzbuild_trends_"
                + LocalDateTime.now().format(FILE_FORMATTER) + ".csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write CSV header
            writer.println("Rank,Hashtag,FrequencyCount");

            List<HashtagEntry> sorted = TrendingHeap.getAllSorted(hashTable);
            int rank = 1;
            for (HashtagEntry entry : sorted) {
                writer.printf("%d,%s,%d%n", rank, entry.getHashtag(), entry.getCount());
                rank++;
            }

            ConsoleUI.printSuccess("Trends exported to: " + filename);
            ConsoleUI.printInfo(sorted.size() + " hashtags written.");
            return filename;

        } catch (IOException e) {
            ConsoleUI.printError("Failed to export trends: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export both files at once.
     */
    public void exportAll() {
        ConsoleUI.printSectionHeader("EXPORT DATA TO CSV");
        exportMessages();
        exportTrends();
        ConsoleUI.printInfo("CSV files saved in the project's root directory.");
    }
}
