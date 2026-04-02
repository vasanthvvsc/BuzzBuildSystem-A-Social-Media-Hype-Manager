package com.buzzbuild.structures;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * ─────────────────────────────────────────────────────────────────
 * DSA: HASH TABLE
 * ─────────────────────────────────────────────────────────────────
 * Purpose  : Store and retrieve hashtag → frequency count mappings.
 * Why HashMap: O(1) average time for both get() and put().
 *              Much faster than a list (O(n) search) when we have
 *              potentially thousands of hashtags to track.
 *
 * Internally uses Java's HashMap which implements a hash table
 * using an array of buckets + chaining for collision resolution.
 * ─────────────────────────────────────────────────────────────────
 */
public class HashTable {

    // Java's HashMap is an implementation of the Hash Table data structure.
    // Key   = hashtag string (e.g., "#Messi")
    // Value = frequency count (integer)
    private HashMap<String, Integer> table;

    public HashTable() {
        this.table = new HashMap<>();
    }

    /**
     * Increment the frequency count for a given hashtag.
     * If it doesn't exist yet, initialize it to 1.
     *
     * DSA: put() and get() are both O(1) average time.
     *
     * @param hashtag e.g., "#Messi"
     */
    public void increment(String hashtag) {
        // getOrDefault returns 0 if hashtag not yet present
        table.put(hashtag, table.getOrDefault(hashtag, 0) + 1);
    }

    /**
     * Decrement the frequency count for a given hashtag (used for undo).
     * Removes the entry if count drops to 0.
     *
     * @param hashtag e.g., "#Messi"
     */
    public void decrement(String hashtag) {
        if (table.containsKey(hashtag)) {
            int current = table.get(hashtag);
            if (current <= 1) {
                table.remove(hashtag); // Clean up zero-count entries
            } else {
                table.put(hashtag, current - 1);
            }
        }
    }

    /**
     * Get the current frequency count for a hashtag.
     *
     * @param hashtag e.g., "#Messi"
     * @return count, or 0 if not found
     */
    public int getCount(String hashtag) {
        return table.getOrDefault(hashtag, 0);
    }

    /**
     * Check if a hashtag exists in the table.
     */
    public boolean contains(String hashtag) {
        return table.containsKey(hashtag);
    }

    /**
     * Returns all hashtag entries as a Set of Map.Entry pairs.
     * Used by TrendingHeap to build the priority queue.
     */
    public Set<Map.Entry<String, Integer>> getAllEntries() {
        return table.entrySet();
    }

    /**
     * Returns all hashtags currently tracked.
     */
    public Set<String> getAllHashtags() {
        return table.keySet();
    }

    /**
     * Total number of unique hashtags tracked.
     */
    public int size() {
        return table.size();
    }

    /**
     * Checks if the table is empty.
     */
    public boolean isEmpty() {
        return table.isEmpty();
    }

    /**
     * Clears all entries.
     */
    public void clear() {
        table.clear();
    }
}
