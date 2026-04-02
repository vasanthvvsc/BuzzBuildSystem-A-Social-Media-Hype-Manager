package com.buzzbuild.structures;

import java.util.PriorityQueue;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * ─────────────────────────────────────────────────────────────────
 * DSA: PRIORITY QUEUE (Max Heap)
 * ─────────────────────────────────────────────────────────────────
 * Purpose  : Rank hashtags by frequency count and efficiently
 *            retrieve the TOP N trending topics.
 *
 * Why Max Heap / Priority Queue:
 *   - The highest-frequency hashtag is always at the root.
 *   - offer() (insert)   → O(log n)
 *   - poll()  (remove max) → O(log n)
 *   - peek()  (view max)   → O(1)
 *
 * This is far more efficient than sorting the entire list every time
 * (sorting = O(n log n) each call vs O(log n) per insert here).
 *
 * Real-world analogy: Twitter's "Trending" sidebar — the most
 * mentioned hashtag always appears first.
 * ─────────────────────────────────────────────────────────────────
 */
public class TrendingHeap {

    /**
     * Inner class representing a hashtag + its frequency count.
     * Implements Comparable so the PriorityQueue knows how to order entries.
     */
    public static class HashtagEntry implements Comparable<HashtagEntry> {
        private String hashtag;
        private int count;

        public HashtagEntry(String hashtag, int count) {
            this.hashtag = hashtag;
            this.count = count;
        }

        public String getHashtag() { return hashtag; }
        public int getCount()      { return count; }

        /**
         * compareTo is reversed (b - a) to make this a MAX heap.
         * Default PriorityQueue in Java is a Min Heap.
         * By reversing, higher count = higher priority = comes out first.
         */
        @Override
        public int compareTo(HashtagEntry other) {
            return Integer.compare(other.count, this.count); // Max heap
        }

        @Override
        public String toString() {
            return String.format("%s (%d)", hashtag, count);
        }
    }

    /**
     * Build a fresh max-heap from the current hashtag frequency table
     * and return the top N trending hashtags.
     *
     * DSA: O(k log k) where k = number of unique hashtags.
     *
     * @param hashTable The current HashTable with all counts.
     * @param topN How many top results to return.
     * @return Sorted list of top N HashtagEntry objects.
     */
    public static List<HashtagEntry> getTopTrending(HashTable hashTable, int topN) {
        // Build a max-heap from all current hashtag entries
        PriorityQueue<HashtagEntry> maxHeap = new PriorityQueue<>();

        for (Map.Entry<String, Integer> entry : hashTable.getAllEntries()) {
            maxHeap.offer(new HashtagEntry(entry.getKey(), entry.getValue()));
        }

        // Poll the top N entries from the heap
        List<HashtagEntry> results = new ArrayList<>();
        int count = 0;
        while (!maxHeap.isEmpty() && count < topN) {
            results.add(maxHeap.poll());
            count++;
        }

        return results;
    }

    /**
     * Get ALL hashtags sorted by frequency (descending).
     * Useful for showing the complete trend list.
     *
     * @param hashTable The current HashTable.
     * @return All hashtags sorted by count descending.
     */
    public static List<HashtagEntry> getAllSorted(HashTable hashTable) {
        return getTopTrending(hashTable, Integer.MAX_VALUE);
    }
}
